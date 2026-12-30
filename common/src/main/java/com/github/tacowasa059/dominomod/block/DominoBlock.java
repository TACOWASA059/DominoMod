package com.github.tacowasa059.dominomod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;


/**
 * A single domino. Rendering (standing/leaning/animated toppling) is fully handled by
 * {@code DominoRenderer}; this block only owns the game logic:
 * <ul>
 *     <li>{@code ROTATION} (0-15) is the facing while standing and the fall direction once fallen.</li>
 *     <li>Walking into a standing domino topples it away from you.</li>
 *     <li>A fallen domino propagates the topple to the up-to-three cells in front of it (a fan)
 *         using deterministic, tick-based {@link Level#scheduleTick scheduled ticks} - no threads.</li>
 *     <li>Right-clicking a fallen domino stands it back up.</li>
 * </ul>
 */
public class DominoBlock extends Block implements EntityBlock {

    public static final IntegerProperty ROTATION = BlockStateProperties.ROTATION_16;
    public static final BooleanProperty FALLEN = BooleanProperty.create("fallen");

    /** Ticks between a domino falling and it knocking over the next one in the chain. */
    private static final int FALL_DELAY = 2;

    private static final VoxelShape SHAPE_STANDING_Z = Block.box(2.0, 0.0, 6.0, 14.0, 16.0, 10.0);
    private static final VoxelShape SHAPE_STANDING_X = Block.box(6.0, 0.0, 2.0, 10.0, 16.0, 14.0);
    private static final VoxelShape SHAPE_FALLEN = Block.box(1.0, 0.0, 1.0, 15.0, 5.0, 15.0);

    public DominoBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(ROTATION, 0).setValue(FALLEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ROTATION, FALLEN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        int rotation = Mth.floor((double) ((180.0F + context.getRotation()) * 16.0F / 360.0F) + 0.5) & 15;
        return this.defaultBlockState().setValue(ROTATION, rotation).setValue(FALLEN, false);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        // The block model is never drawn by the chunk mesh; DominoRenderer draws it every frame so
        // it can apply an arbitrary yaw + lean that the JSON model system cannot express.
        return RenderShape.INVISIBLE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DominoBlockEntity(pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (state.getValue(FALLEN)) {
            return SHAPE_FALLEN;
        }
        return isThinAlongZ(state.getValue(ROTATION)) ? SHAPE_STANDING_Z : SHAPE_STANDING_X;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        // No collision: entities walk straight through and knock dominoes over.
        return Shapes.empty();
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || state.getValue(FALLEN)) {
            return;
        }
        if (!(entity instanceof LivingEntity)) {
            return;
        }
        if (entity instanceof Player player && player.isSpectator()) {
            return;
        }
        // The domino topples away from the entity that touched it.
        double hintX = (pos.getX() + 0.5) - entity.getX();
        double hintZ = (pos.getZ() + 0.5) - entity.getZ();
        toppleFrom(level, pos, state, hintX, hintZ);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!state.getValue(FALLEN)) {
            return InteractionResult.PASS;
        }
        // A domino that another one is leaning on cannot be stood up - doing so would clip into the
        // leaning domino. You must stand up the domino behind it first (i.e. reverse the chain order).
        if (isLeanedOn(level, pos)) {
            return InteractionResult.CONSUME;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(FALLEN, false), Block.UPDATE_ALL);
            if (level.getBlockEntity(pos) instanceof DominoBlockEntity domino) {
                domino.reset();
            }
            level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.7F, 1.2F);
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * True if a fallen neighbour is currently resting (leaning) onto this domino, i.e. some adjacent
     * fallen domino's forward cell points here and it fell with a neighbour to lean against.
     */
    private static boolean isLeanedOn(Level level, BlockPos pos) {
        for (int dy : new int[]{0, 1, -1}) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    BlockPos from = pos.offset(dx, dy, dz);
                    BlockState neighbor = level.getBlockState(from);
                    if (!(neighbor.getBlock() instanceof DominoBlock) || !neighbor.getValue(FALLEN)) {
                        continue;
                    }
                    int[] forward = forwardCell(neighbor.getValue(ROTATION));
                    if (from.getX() + forward[0] != pos.getX() || from.getZ() + forward[1] != pos.getZ()) {
                        continue;
                    }
                    if (level.getBlockEntity(from) instanceof DominoBlockEntity domino && domino.restsOnNeighbor()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        // Schedule a gravity check (mirrors vanilla falling blocks).
        level.scheduleTick(pos, this, FALL_DELAY);
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess,
            BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        // Re-check support whenever a neighbour (notably the block below) changes.
        scheduledTickAccess.scheduleTick(pos, this, FALL_DELAY);
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    /**
     * Scheduled-tick handler. Two jobs:
     * <ol>
     *     <li>Gravity: if the block below is gone, drop straight down until something supports it.</li>
     *     <li>Chain propagation: a freshly toppled domino knocks over the standing dominoes in the
     *         (up to three) cells in front of it.</li>
     * </ol>
     */
    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockState(pos.below()).isAir() && pos.getY() > level.getMinY()) {
            fallDown(level, pos, state);
            return;
        }
        if (!state.getValue(FALLEN) || !(level.getBlockEntity(pos) instanceof DominoBlockEntity domino)) {
            return;
        }
        // The domino it was leaning on has been broken or moved: nothing holds it up any more.
        if (domino.restsOnNeighbor() && !hasDominoAhead(level, pos, state.getValue(ROTATION))) {
            domino.layFlat();
        }
        // Only propagate within a short window after this domino fell, so that unrelated neighbour
        // updates (e.g. placing a new domino next to a fallen one) do not trigger a topple.
        if (domino.isFalling() && level.getGameTime() - domino.getFallStartTime() <= FALL_DELAY + 2L) {
            propagate(state, level, pos);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        if (state.is(newState.getBlock())) {
            return; // only a state change, the domino is still there
        }
        // A supporter can be a diagonal neighbour, which gets no shape update, so wake all eight.
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos next = pos.offset(dx, 0, dz);
                if ((dx != 0 || dz != 0) && level.getBlockState(next).getBlock() instanceof DominoBlock domino) {
                    level.scheduleTick(next, domino, FALL_DELAY);
                }
            }
        }
    }

    private static void propagate(BlockState state, ServerLevel level, BlockPos pos) {
        int k = state.getValue(ROTATION);
        if (k % 4 == 0) {
            // Cardinal (0/90/180/270 deg): falls straight at one cell. A straight row stays straight
            // and never knocks a parallel row.
            toppleInColumn(level, pos, forwardCell(k));
        } else if (k % 4 == 2) {
            // 45 deg diagonal: the wide body sweeps across three cells - the diagonal cell plus the
            // two orthogonal cells next to it.
            toppleInColumn(level, pos, forwardCell(k));
            toppleInColumn(level, pos, forwardCell((k + 2) & 15));
            toppleInColumn(level, pos, forwardCell((k + 14) & 15));
        } else {
            // 22.5 deg: aimed between two cells, so it can topple both of the cells it straddles.
            toppleInColumn(level, pos, forwardCell((k + 15) & 15));
            toppleInColumn(level, pos, forwardCell((k + 1) & 15));
        }
    }

    /** Topples the first standing domino found in the given forward cell (checking y, y-1, y+1). */
    private static boolean toppleInColumn(ServerLevel level, BlockPos pos, int[] delta) {
        if (delta[0] == 0 && delta[1] == 0) {
            return false;
        }
        for (int dy : new int[]{0, -1, 1}) {
            BlockPos next = pos.offset(delta[0], dy, delta[1]);
            BlockState nextState = level.getBlockState(next);
            if (nextState.getBlock() instanceof DominoBlock dominoBlock && !nextState.getValue(FALLEN)) {
                dominoBlock.toppleFrom(level, next, nextState, next.getX() - pos.getX(), next.getZ() - pos.getZ());
                return true;
            }
        }
        return false;
    }

    /** Moves the domino (and its block entity data) one cell straight down and keeps it falling. */
    private void fallDown(ServerLevel level, BlockPos pos, BlockState state) {
        BlockPos below = pos.below();
        long fallStart = Long.MIN_VALUE;
        boolean rests = false;
        if (level.getBlockEntity(pos) instanceof DominoBlockEntity domino) {
            fallStart = domino.getFallStartTime();
            rests = domino.restsOnNeighbor();
        }
        level.removeBlock(pos, false);
        level.setBlock(below, state, Block.UPDATE_ALL);
        if (level.getBlockEntity(below) instanceof DominoBlockEntity domino) {
            domino.restore(fallStart, rests);
        }
        if (level.getBlockState(below.below()).isAir() && below.getY() > level.getMinY()) {
            level.scheduleTick(below, this, 1);
        } else {
            // Landed on something solid.
            level.playSound(null, below, SoundEvents.WOOD_FALL, SoundSource.BLOCKS, 0.6F, 0.8F);
        }
    }

    /** Topples a standing domino so that it falls in the direction of {@code (hintX, hintZ)}. */
    public void toppleFrom(Level level, BlockPos pos, BlockState state, double hintX, double hintZ) {
        int rotation = state.getValue(ROTATION);
        double[] facing = direction(rotation);
        int fallRotation = (facing[0] * hintX + facing[1] * hintZ) < 0 ? (rotation + 8) & 15 : rotation;
        topple(level, pos, state, fallRotation);
    }

    private void topple(Level level, BlockPos pos, BlockState state, int fallRotation) {
        boolean restsOnNeighbor = hasDominoAhead(level, pos, fallRotation);
        BlockState fallen = state.setValue(ROTATION, fallRotation).setValue(FALLEN, true);
        level.setBlock(pos, fallen, Block.UPDATE_ALL);
        if (level.getBlockEntity(pos) instanceof DominoBlockEntity domino) {
            domino.startFalling(level.getGameTime(), restsOnNeighbor);
        }
        level.playSound(null, pos, SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.7F,
                0.9F + level.getRandom().nextFloat() * 0.2F);
        level.scheduleTick(pos, this, FALL_DELAY);
    }

    private static boolean hasDominoAhead(Level level, BlockPos pos, int fallRotation) {
        int[] delta = forwardCell(fallRotation);
        if (delta[0] == 0 && delta[1] == 0) {
            return false;
        }
        return level.getBlockState(pos.offset(delta[0], 0, delta[1])).getBlock() instanceof DominoBlock;
    }

    /** Unit facing vector for a rotation index, matching the placement convention (k=0 faces +Z). */
    private static double[] direction(int rotation) {
        double angle = 2.0 * Math.PI * rotation / 16.0;
        return new double[]{-Math.sin(angle), Math.cos(angle)};
    }

    /** Nearest integer cell offset in the facing direction of a rotation index. */
    private static int[] forwardCell(int rotation) {
        double[] dir = direction(rotation);
        return new int[]{Math.round((float) dir[0]), Math.round((float) dir[1])};
    }

    private static boolean isThinAlongZ(int rotation) {
        switch (rotation) {
            case 2:
            case 3:
            case 4:
            case 5:
            case 10:
            case 11:
            case 12:
            case 13:
                return false;
            default:
                return true;
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(ROTATION, rotation.rotate(state.getValue(ROTATION), 16));
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(ROTATION, mirror.mirror(state.getValue(ROTATION), 16));
    }
}
