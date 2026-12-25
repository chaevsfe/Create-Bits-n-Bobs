package com.kipti.bnb.content.trinkets.light.headlamp;

import com.kipti.bnb.foundation.data.DyeColors;
import com.kipti.bnb.registry.content.BnbShapes;
import com.kipti.bnb.content.trinkets.light.foundation.LightBlock;
import com.kipti.bnb.registry.content.BnbBlockEntities;
import com.kipti.bnb.registry.content.blocks.BnbTrinketBlocks;
import com.zurrtum.create.content.equipment.wrench.IWrenchable;
import com.zurrtum.create.foundation.block.BreakControlBlock;
import com.zurrtum.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.atomic.AtomicReference;

public class HeadlampBlock extends LightBlock implements IBE<HeadlampBlockEntity>, IWrenchable, BreakControlBlock {

    public HeadlampBlock(final Properties p_52591_) {
        super(p_52591_, BnbShapes.LIGHTBULB_SHAPE);
    }

    @Override
    public void setPlacedBy(final @NotNull Level level, final @NotNull BlockPos pos, final @NotNull BlockState state, @Nullable final LivingEntity placer, final @NotNull ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer == null) {
            return;
        }

        final Vec3 location = getPlayerLocationInBlock(pos, placer);
        this.withBlockEntityDo(level, pos, (headlampBlockEntity) -> {
            if (level.isClientSide() || headlampBlockEntity.getExistingPlacements().isEmpty()) {
                headlampBlockEntity.placeHeadlampIntoBlock(location.subtract(Vec3.atCenterOf(pos)), state.getValue(FACING));
            }
        });
    }

    private static @NotNull Vec3 getPlayerLocationInBlock(final BlockPos pos, @NotNull final LivingEntity placer) {
        final double range = placer.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE) + 1;
        final HitResult hitResult = placer.pick(range, 1, false);
        Vec3 location = hitResult.getLocation();
        final Vec3 direction = placer.getLookAngle();

        final AABB hitBox = new AABB(pos);
        location = hitBox.clip(location.add(direction.scale(2)), location).orElse(location);
        return location;
    }

    @Override
    public boolean hasDynamicShape() {
        return true;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(@NotNull final BlockPlaceContext pContext) {
        final AtomicReference<BlockState> stateForPlacement = new AtomicReference<>(super.getStateForPlacement(pContext));
        if (stateForPlacement.get() == null)
            return null;

        final Level level = pContext.getLevel();
        final BlockPos pos = pContext.getClickedPos();
        final BlockState blockState = level.getBlockState(pos);
        final HeadlampBlockEntity fpbe = this.getBlockEntity(level, pos);

        final Vec3 location = pContext.getClickLocation().subtract(Vec3.atCenterOf(pos));

        if (blockState.is(this) && fpbe != null) {
            if (!level.isClientSide()) {
                this.withBlockEntityDo(level, pos, (headlampBlockEntity) -> {
                    final boolean placed = headlampBlockEntity
                            .placeHeadlampIntoBlock(location, blockState.getValue(FACING));
                    if (!placed) {
                        stateForPlacement.set(null);
                    }
                });
                level.playSound(null, pos, this.soundType.getPlaceSound(), SoundSource.BLOCKS);
            }
            stateForPlacement.set(blockState);
        }
        return stateForPlacement.get();
    }

    @Override
    protected @NotNull VoxelShape getShape(final BlockState state, @NotNull final BlockGetter level, @NotNull final BlockPos pos, @NotNull final CollisionContext context) {
        return level.getBlockEntity(pos) instanceof final HeadlampBlockEntity headlampBlockEntity ?
                headlampBlockEntity.getShape(state, level, pos, context) :
                BnbShapes.HEADLAMP_FALLBACK.get(state.getValue(FACING));
    }

    @Override
    public boolean onDestroyedByPlayer(final BlockState state, final Level level, final BlockPos pos, final Player player) {
        if (player.isCrouching() || !(level.getBlockEntity(pos) instanceof final HeadlampBlockEntity headlampBlockEntity))
            return true;
        if (level.isClientSide())
            return headlampBlockEntity.getExistingPlacements().isEmpty();
        final Vec3 location = this.getPlayerLocationInBlockExact(pos, level, player);
        if (!headlampBlockEntity.removeNearestHeadlamp(location.subtract(Vec3.atCenterOf(pos)), state.getValue(FACING)))
            return true;
        if (!player.isCreative())
            HeadlampBlock.popResource(level, pos, BnbTrinketBlocks.HEADLAMP.asStack());
        return false;
    }

    private Vec3 getPlayerLocationInBlockExact(final BlockPos pos, final Level level, @NotNull final LivingEntity placer) {
        final double range = placer.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE) + 1;
        final HitResult hitResult = placer.pick(range, 1, false);
        final Vec3 location = hitResult.getLocation();
        final Vec3 direction = placer.getLookAngle();

        final BlockHitResult clip = level.getBlockState(pos).getShape(level, pos).clip(location, direction.scale(2), pos);
        if (clip == null) {
            return location;
        }
        return clip.getLocation();

    }

    @Override
    protected @NotNull InteractionResult useItemOn(final ItemStack stack, final @NotNull BlockState state, final @NotNull Level level, final @NotNull BlockPos pos, final @NotNull Player player, final @NotNull InteractionHand hand, final @NotNull BlockHitResult hitResult) {
        if (stack.getItem() instanceof final DyeItem dyeItem) {
            if (level.getBlockEntity(pos) instanceof final HeadlampBlockEntity headlampBlockEntity) {
                headlampBlockEntity.placeDyeColorIntoBlock(
                        DyeColors.of(stack),
                        hitResult.getLocation().subtract(Vec3.atCenterOf(pos)),
                        state.getValue(FACING)
                );
            }
            return InteractionResult.SUCCESS;
        }

        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected @NotNull BlockState rotate(final @NotNull BlockState state, final @NotNull Rotation rotation) {
        return super.rotate(state, rotation)
                .setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public boolean canBeReplaced(final @NotNull BlockState state, final BlockPlaceContext useContext) {
        if (useContext.isSecondaryUseActive())
            return false;
        final ItemStack stack = useContext.getItemInHand();
        if (stack.getItem() instanceof final BlockItem blockItem && blockItem.getBlock() != this)
            return super.canBeReplaced(state, useContext);
        final Vec3 location = useContext.getClickLocation();

        final BlockPos pos = useContext.getClickedPos();
        if (useContext.getLevel().getBlockEntity(pos) instanceof final HeadlampBlockEntity headlampBlockEntity) {
            return headlampBlockEntity.canPlaceHeadlampIntoBlock(location.subtract(Vec3.atCenterOf(pos)), state.getValue(FACING));
        }
        return super.canBeReplaced(state, useContext);
    }

    @Override
    protected boolean propagatesSkylightDown(final BlockState state) {
        return true;
    }

    @Override
    public InteractionResult onSneakWrenched(final BlockState state, final UseOnContext context) {
        final Level world = context.getLevel();
        final BlockPos pos = context.getClickedPos();
        final Player player = context.getPlayer();
        final Vec3 location = this.getPlayerLocationInBlockExact(context.getClickedPos(), context.getLevel(), context.getPlayer());

        if (!(world instanceof final ServerLevel serverLevel))
            return InteractionResult.SUCCESS;

        if (!player.isCreative()) {
            Block.getDrops(state, serverLevel, pos, world.getBlockEntity(pos), player, context.getItemInHand()).forEach(itemStack -> player.getInventory().placeItemBackInInventory(itemStack, Prediction.SERVER_ONLY));
        }

        state.spawnAfterBreak(serverLevel, pos, ItemStack.EMPTY, true);

        this.withBlockEntityDo(world, pos, (headlampBlockEntity) -> {
            if (headlampBlockEntity.getExistingPlacements().size() > 1) {
                headlampBlockEntity.removeNearestHeadlamp(location.subtract(Vec3.atCenterOf(context.getClickedPos())), state.getValue(FACING));
            } else {
                world.destroyBlock(pos, false);
            }
        });

        IWrenchable.playRemoveSound(world, pos);
        return InteractionResult.SUCCESS;
    }

    @Override
    public Class<HeadlampBlockEntity> getBlockEntityClass() {
        return HeadlampBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends HeadlampBlockEntity> getBlockEntityType() {
        return BnbBlockEntities.HEADLAMP.get();
    }

}

