package com.kipti.bnb.content.decoration.truss;

import net.minecraft.world.level.block.Block;
import com.kipti.bnb.content.decoration.dyeable.DyeableTransitionHelper;
import com.kipti.bnb.registry.content.blocks.deco.BnbDecorativeBlocks;
import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.content.fluids.FluidTransportBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.NonNull;

public class TrussBlockItem extends BlockItem {

    public TrussBlockItem(final Block block, final Properties properties) {
        super(block, properties);
    }

    @Override
    public @NonNull InteractionResult useOn(final UseOnContext context) {
        final BlockPos clickedPos = clickedBlockPos(context);
        final Level level = context.getLevel();

        final BlockState clickedState = level.getBlockState(clickedPos);

        if (clickedState.is(AllBlocks.FLUID_PIPE)) {
            FluidTransportBehaviour.cacheFlows(level, clickedPos);
            DyeableTransitionHelper.saveCurrentDye(level, clickedPos);
            level.setBlockAndUpdate(
                    clickedPos, BnbDecorativeBlocks.METAL_TRUSS_PIPE.getDefaultState()
                            .setValue(
                                    TrussFluidPipeBlock.AXIS,
                                    this.getAxisOfPipe(clickedState, context.getClickedFace())
                            )
                            .setValue(
                                    BlockStateProperties.WATERLOGGED,
                                    clickedState.getValue(BlockStateProperties.WATERLOGGED)
                            )
            );
            DyeableTransitionHelper.applyPreviousDye(level, clickedPos);
            FluidTransportBehaviour.loadFlows(level, clickedPos);
            level.playSound(
                    context.getPlayer(),
                    clickedPos,
                    BnbDecorativeBlocks.METAL_TRUSS_PIPE.getDefaultState().getSoundType().getPlaceSound(),
                    SoundSource.BLOCKS,
                    0.5f,
                    1.25f
            );
            return InteractionResult.SUCCESS;
        }

        return super.useOn(context);
    }

    private static BlockPos clickedBlockPos(final UseOnContext context) {
        if (context instanceof final BlockPlaceContext placeContext && !placeContext.replacingClickedOnBlock()) {
            return placeContext.getClickedPos().relative(placeContext.getClickedFace().getOpposite());
        }
        return context.getClickedPos();
    }

    private Direction.Axis getAxisOfPipe(final BlockState clickedState, final Direction clickedFace) {
        Direction.Axis singlePipeAxis = null;
        for (final Direction direction : Direction.values()) {
            if (clickedState.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction))) {
                if (singlePipeAxis == null) {
                    singlePipeAxis = direction.getAxis();
                } else if (singlePipeAxis != direction.getAxis()) {
                    return clickedFace.getAxis();
                }
            }
        }
        return singlePipeAxis;
    }
}
