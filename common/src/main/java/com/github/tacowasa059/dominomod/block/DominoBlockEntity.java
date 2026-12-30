package com.github.tacowasa059.dominomod.block;

import com.github.tacowasa059.dominomod.registry.ModContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Stores the data the renderer needs to animate a toppling domino: the game time at which the
 * fall started (so the client can interpolate the tilt) and whether the domino is resting against
 * a neighbour ahead of it (a partial lean) or has fallen flat to the ground.
 */
public class DominoBlockEntity extends BlockEntity {

    private static final String KEY_FALL_START = "FallStart";
    private static final String KEY_RESTS = "RestsOnNeighbor";

    /** Game time the topple started, or {@link Long#MIN_VALUE} while standing. */
    private long fallStartTime = Long.MIN_VALUE;
    private boolean restsOnNeighbor = false;

    public DominoBlockEntity(BlockPos pos, BlockState state) {
        super(ModContent.DOMINO_BLOCK_ENTITY.get(), pos, state);
    }

    public void startFalling(long gameTime, boolean restsOnNeighbor) {
        this.fallStartTime = gameTime;
        this.restsOnNeighbor = restsOnNeighbor;
        markUpdated();
    }

    public void reset() {
        this.fallStartTime = Long.MIN_VALUE;
        this.restsOnNeighbor = false;
        markUpdated();
    }

    /** Restores the animation state after the block (and its data) is relocated, e.g. by gravity. */
    public void restore(long fallStartTime, boolean restsOnNeighbor) {
        this.fallStartTime = fallStartTime;
        this.restsOnNeighbor = restsOnNeighbor;
        markUpdated();
    }

    /** Drops a leaning domino all the way to the ground (its support is gone). */
    public void layFlat() {
        this.restsOnNeighbor = false;
        markUpdated();
    }

    public boolean isFalling() {
        return fallStartTime != Long.MIN_VALUE;
    }

    public long getFallStartTime() {
        return fallStartTime;
    }

    public boolean restsOnNeighbor() {
        return restsOnNeighbor;
    }

    private void markUpdated() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong(KEY_FALL_START, fallStartTime);
        output.putBoolean(KEY_RESTS, restsOnNeighbor);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.fallStartTime = input.getLongOr(KEY_FALL_START, Long.MIN_VALUE);
        this.restsOnNeighbor = input.getBooleanOr(KEY_RESTS, false);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
