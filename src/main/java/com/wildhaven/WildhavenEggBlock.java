package com.wildhaven;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.TurtleEggBlock;

public class WildhavenEggBlock extends TurtleEggBlock {
    public WildhavenEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BlockStateProperties.HATCH, 0));
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!isWarmNest(level, pos) || random.nextInt(12) != 0) return;
        int crack = state.getValue(BlockStateProperties.HATCH);
        if (crack < 2) {
            level.setBlock(pos, state.setValue(BlockStateProperties.HATCH, crack + 1), 2);
        } else {
            List<Species> eggSpecies = Species.ALL.stream()
                    .filter(species -> SpeciesStats.isEggLayer(species.id()))
                    .toList();
            if (eggSpecies.isEmpty()) return;
            Species species = eggSpecies.get(random.nextInt(eggSpecies.size()));
            EntityType<?> type = Wildhaven.ANIMALS.get(species).get();
            LivingEntity entity = (LivingEntity) type.create(level);
            if (entity != null) {
                if (entity instanceof AgeableMob baby) baby.setBaby(true);
                entity.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                        random.nextFloat() * 360.0F, 0);
                level.addFreshEntity(entity);
            }
            level.removeBlock(pos, false);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(InteractionHand.MAIN_HAND);
        if ((held.is(Items.HAY_BLOCK) || held.is(Items.OAK_LEAVES) || held.is(Items.SPRUCE_LEAVES)
                || held.is(Items.WHEAT)) && level instanceof ServerLevel) {
            level.setBlock(pos, state.setValue(BlockStateProperties.HATCH, 0), 2);
            if (!player.getAbilities().instabuild) held.shrink(1);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    private static boolean isWarmNest(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            BlockState state = level.getBlockState(neighbor);
            if (state.is(Blocks.HAY_BLOCK) || state.is(BlockTags.LEAVES)
                    || state.is(Blocks.CAMPFIRE) && state.getValue(net.minecraft.world.level.block.CampfireBlock.LIT)
                    || state.is(Blocks.LANTERN) || state.is(Blocks.SOUL_LANTERN)
                    || state.is(Blocks.WATER)) return true;
        }
        return false;
    }
}
