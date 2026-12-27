package com.wildhaven;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;

public class WildAnimal extends Animal {
    private java.util.UUID owner;
    private boolean stay;

    public WildAnimal(EntityType<? extends WildAnimal> type, Level level) {
        super(type, level);
        if (species().aquatic()) moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.02F, 0.1F, true);
    }

    public Species species() {
        return Species.byId(BuiltInRegistries.ENTITY_TYPE.getKey(getType()).getPath());
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(2, new Goal() {
            { setFlags(java.util.EnumSet.of(Goal.Flag.MOVE)); }
            @Override public boolean canUse() { return stay; }
            @Override public void start() { getNavigation().stop(); }
        });
        goalSelector.addGoal(3, new Goal() {
            private net.minecraft.world.entity.player.Player friend;
            { setFlags(java.util.EnumSet.of(Goal.Flag.MOVE)); }
            @Override public boolean canUse() {
                friend = owner == null || stay ? null : level().getPlayerByUUID(owner);
                return friend != null && distanceToSqr(friend) > 64;
            }
            @Override public boolean canContinueToUse() {
                return !stay && friend != null && friend.isAlive() && distanceToSqr(friend) > 9;
            }
            @Override public void tick() { getNavigation().moveTo(friend, 1.2); }
            @Override public void stop() { getNavigation().stop(); }
        });
        if (species().aquatic()) {
            goalSelector.addGoal(1, new BreedGoal(this, 1.0));
            goalSelector.addGoal(2, new RandomSwimmingGoal(this, 1.0, 20));
            goalSelector.addGoal(3, new TemptGoal(this, 1.2, this::isFood, false));
        } else {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(1, new PanicGoal(this, 1.5));
            goalSelector.addGoal(2, new BreedGoal(this, 1.0));
            goalSelector.addGoal(3, new TemptGoal(this, 1.2, this::isFood, false));
            goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
            goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        }
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, net.minecraft.world.entity.player.Player.class, 6.0F));
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return species().aquatic() ? new WaterBoundPathNavigation(this, level) : super.createNavigation(level);
    }

    // Animal rejects spawn spots that contain liquid, which would block every aquatic species
    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return species().aquatic() ? level.isUnobstructed(this) : super.checkSpawnObstruction(level);
    }

    // Animal scores dim places below zero, which would reject spawns in darker water
    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return species().aquatic() ? 0.0F : super.getWalkTargetValue(pos, level);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return species().aquatic();
    }

    @Override
    public boolean isPushedByFluid() {
        return !species().aquatic();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        // Birds flutter down instead of dropping
        if (species().shape().equals("bird") && !onGround() && getDeltaMovement().y < 0) {
            setDeltaMovement(getDeltaMovement().multiply(1, 0.6, 1));
            fallDistance = 0;
        }
    }

    @Override
    public net.minecraft.world.InteractionResult mobInteract(net.minecraft.world.entity.player.Player player,
                                                           net.minecraft.world.InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!isBaby()) {
            if (owner == null && isFood(stack)) {
                if (!level().isClientSide) {
                    Taming.Rule rule = Taming.of(species().id());
                    if (rule.sneak() && !player.isShiftKeyDown()) {
                        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                                "Too shy! Crouch while feeding"), true);
                        return net.minecraft.world.InteractionResult.SUCCESS;
                    }
                    usePlayerItem(player, hand, stack);
                    boolean tamed = random.nextInt(rule.chance()) == 0;
                    if (tamed) {
                        owner = player.getUUID();
                        level().broadcastEntityEvent(this, (byte) 18); // hearts
                    }
                    player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                            tamed ? "Tamed!" : "Not tamed yet, keep feeding"), true);
                }
                return net.minecraft.world.InteractionResult.sidedSuccess(level().isClientSide);
            }
            if (!level().isClientSide && stack.isEmpty() && hand == net.minecraft.world.InteractionHand.MAIN_HAND
                    && player.getUUID().equals(owner)) {
                stay = !stay;
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        stay ? "Staying here" : "Following you"), true);
                return net.minecraft.world.InteractionResult.SUCCESS;
            }
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (owner != null) tag.putUUID("Owner", owner);
        tag.putBoolean("Stay", stay);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) owner = tag.getUUID("Owner");
        stay = tag.getBoolean("Stay");
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return Taming.of(species().id()).accepts(stack.getItem());
    }

    @Override
    @SuppressWarnings("unchecked")
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        return ((EntityType<WildAnimal>) getType()).create(level);
    }
}
