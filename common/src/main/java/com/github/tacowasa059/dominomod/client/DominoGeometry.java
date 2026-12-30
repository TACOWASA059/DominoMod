package com.github.tacowasa059.dominomod.client;

import com.github.tacowasa059.dominomod.block.DominoBlock;
import com.github.tacowasa059.dominomod.block.DominoBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Shared geometry for the toppling domino: the exact yaw + lean + hinge transform the
 * {@link DominoRenderer} draws with, exposed so the click/selection code ({@link DominoTargeting})
 * can build an oriented bounding box that matches the rendered body instead of the axis-aligned
 * block cell. Keeping the transform in one place guarantees the hitbox and the model never drift.
 */
public final class DominoGeometry {

    /** How long (ticks) the topple animation takes. */
    public static final float FALL_DURATION_TICKS = 4.0F;
    /** Lean from vertical when the domino comes to rest against the next domino. */
    public static final float REST_ANGLE = 74.0F;
    /** Lean from vertical when nothing is ahead and the domino falls flat. */
    public static final float FLAT_ANGLE = 90.0F;
    /** Model-local Z of the front (north) bottom edge the domino pivots on. */
    public static final float HINGE_Z = 6.0F / 16.0F;

    // The standing model slab: x[2,14] y[0,24] z[6,10] in pixels (the model is 1.5 blocks tall).
    // Centre is (0.5, 0.75, 0.5); half extents below (in blocks).
    private static final double CENTRE_Y = 12.0 / 16.0;
    private static final double HALF_X = 6.0 / 16.0;
    private static final double HALF_Y = 12.0 / 16.0;
    private static final double HALF_Z = 2.0 / 16.0;

    private DominoGeometry() {
    }

    /** Current lean angle (degrees from vertical), matching the renderer's animated tilt. */
    public static float leanDegrees(BlockState state, DominoBlockEntity domino, float partialTick) {
        if (!state.getValue(DominoBlock.FALLEN)) {
            return 0.0F;
        }
        boolean rests = domino != null && domino.restsOnNeighbor();
        float target = rests ? REST_ANGLE : FLAT_ANGLE;
        float progress = 1.0F;
        if (domino != null && domino.isFalling() && domino.getLevel() != null) {
            long now = domino.getLevel().getGameTime();
            float t = (now - domino.getFallStartTime() + partialTick) / FALL_DURATION_TICKS;
            progress = easeOut(Math.clamp(t, 0.0F, 1.0F));
        }
        return progress * target;
    }

    /** Decelerating ease so the domino settles instead of snapping. */
    public static float easeOut(float t) {
        float inv = 1.0F - t;
        return 1.0F - inv * inv;
    }

    /** Builds the oriented bounding box of the rendered body at {@code pos}, in world space. */
    public static Obb body(BlockPos pos, BlockState state, DominoBlockEntity domino, float partialTick) {
        double yaw = Math.toRadians(180.0 - state.getValue(DominoBlock.ROTATION) * 22.5);
        double lean = Math.toRadians(leanDegrees(state, domino, partialTick));
        Vec3 centre = transform(new Vec3(0.5, CENTRE_Y, 0.5), yaw, lean)
                .add(pos.getX(), pos.getY(), pos.getZ());
        Vec3 u = axis(new Vec3(1.0, 0.0, 0.0), yaw, lean);
        Vec3 v = axis(new Vec3(0.0, 1.0, 0.0), yaw, lean);
        Vec3 w = axis(new Vec3(0.0, 0.0, 1.0), yaw, lean);
        return new Obb(centre, u, v, w, HALF_X, HALF_Y, HALF_Z);
    }

    /** Applies the full renderer transform (centre yaw, then hinge tilt) to a model-space point. */
    private static Vec3 transform(Vec3 p, double yaw, double lean) {
        double hinge = HINGE_Z - 0.5;
        Vec3 q = p.subtract(0.5, 0.0, 0.5);
        q = q.add(0.0, 0.0, -hinge);
        q = rotXneg(q, lean);
        q = q.add(0.0, 0.0, hinge);
        q = rotY(q, yaw);
        return q.add(0.5, 0.0, 0.5);
    }

    /** Rotates a direction by the transform's linear part (translations drop out). */
    private static Vec3 axis(Vec3 dir, double yaw, double lean) {
        return rotY(rotXneg(dir, lean), yaw);
    }

    /** Rotation about +Y, matching {@code Axis.YP}. */
    private static Vec3 rotY(Vec3 p, double rad) {
        double c = Math.cos(rad), s = Math.sin(rad);
        return new Vec3(p.x * c + p.z * s, p.y, -p.x * s + p.z * c);
    }

    /** Rotation about -X, matching {@code Axis.XN} (the forward topple). */
    private static Vec3 rotXneg(Vec3 p, double rad) {
        double c = Math.cos(rad), s = Math.sin(rad);
        return new Vec3(p.x, p.y * c + p.z * s, -p.y * s + p.z * c);
    }

    /** An oriented box: centre, three orthonormal axes and their half extents. */
    public static final class Obb {
        private final Vec3 centre;
        private final Vec3[] axes;
        private final double[] half;

        Obb(Vec3 centre, Vec3 u, Vec3 v, Vec3 w, double hu, double hv, double hw) {
            this.centre = centre;
            this.axes = new Vec3[]{u, v, w};
            this.half = new double[]{hu, hv, hw};
        }

        /**
         * Ray/box intersection (slab method). {@code dir} must be unit length; the returned value is
         * then the distance from {@code origin} to the entry point, or {@link Double#NaN} on a miss.
         */
        public double clip(Vec3 origin, Vec3 dir) {
            Vec3 p = centre.subtract(origin);
            double tMin = Double.NEGATIVE_INFINITY;
            double tMax = Double.POSITIVE_INFINITY;
            for (int i = 0; i < 3; i++) {
                double e = axes[i].dot(p);
                double f = axes[i].dot(dir);
                if (Math.abs(f) > 1.0e-7) {
                    double t1 = (e - half[i]) / f;
                    double t2 = (e + half[i]) / f;
                    if (t1 > t2) {
                        double tmp = t1;
                        t1 = t2;
                        t2 = tmp;
                    }
                    tMin = Math.max(tMin, t1);
                    tMax = Math.min(tMax, t2);
                    if (tMin > tMax) {
                        return Double.NaN;
                    }
                } else if (-e - half[i] > 0.0 || -e + half[i] < 0.0) {
                    // Ray runs parallel to this slab and starts outside it.
                    return Double.NaN;
                }
            }
            if (tMax < 0.0) {
                return Double.NaN;
            }
            return tMin >= 0.0 ? tMin : tMax;
        }

        /** World direction of the box face the given point lies on (used as the placement face). */
        public Direction faceFor(Vec3 point) {
            Vec3 p = point.subtract(centre);
            int bi = 0;
            double bestRatio = -1.0;
            double sign = 1.0;
            for (int i = 0; i < 3; i++) {
                double local = axes[i].dot(p);
                double ratio = Math.abs(local) / half[i];
                if (ratio > bestRatio) {
                    bestRatio = ratio;
                    bi = i;
                    sign = local < 0.0 ? -1.0 : 1.0;
                }
            }
            Vec3 n = axes[bi].scale(sign);
            return Direction.getApproximateNearest(n.x, n.y, n.z);
        }
    }
}
