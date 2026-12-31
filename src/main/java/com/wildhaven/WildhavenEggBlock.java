package com.wildhaven;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.TurtleEggBlock;

public class WildhavenEggBlock extends TurtleEggBlock {
    public static final IntegerProperty CRACK = IntegerProperty.create("hatch", 0, 2);

    public WildhavenEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(CRACK, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CRACK);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isRaining() && random.nextInt(20) != 0) return;
        int crack = state.getValue(CRACK);
        if (crack < 2) {
            level.setBlock(pos, state.setValue(CRACK, crack + 1), 2);
        } else {
            List<Species> eggSpecies = Species.ALL.stream()
                    .filter(species -> species.shape().equals("bird")
                            || species.shape().equals("reptile")
                            || species.id().contains("turtle"))
                    .toList();
            if (eggSpecies.isEmpty()) return;
            Species species = eggSpecies.get(random.nextInt(eggSpecies.size()));
            EntityType<?> type = Wildhaven.ANIMALS.get(species).get();
            LivingEntity entity = (LivingEntity) type.create(level);
            if (entity instanceof AgeableMob baby) baby.setBaby(true);
            if (entity != null) {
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
        if (!held.isEmpty() && level instanceof ServerLevel) {
            level.setBlock(pos, state.setValue(CRACK, 0), 2);
            if (!player.getAbilities().instabuild) held.shrink(1);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }
}
