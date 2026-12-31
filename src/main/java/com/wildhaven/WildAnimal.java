package com.wildhaven;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import java.util.Set;
import java.util.EnumSet;

public class WildAnimal extends Animal implements PlayerRideableJumping {
    public enum BabyCarryType {
        NONE,
        POUCH,
        CLING_BACK,
        FOLLOW_MOM,
        SWIM_RIDE
    }

    private static final EntityDataAccessor<Boolean> DATA_SITTING =
            SynchedEntityData.defineId(WildAnimal.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_SADDLED =
            SynchedEntityData.defineId(WildAnimal.class, EntityDataSerializers.BOOLEAN);

    private java.util.UUID owner;
    private boolean stay;
    private boolean mountJumpPending;
    private float mountJumpStrength;

    public WildAnimal(EntityType<? extends WildAnimal> type, Level level) {
        super(type, level);
        if (species().aquatic()) moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.02F, 0.1F, true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SITTING, false);
        builder.define(DATA_SADDLED, false);
    }

    public boolean isSitting() {
        return entityData.get(DATA_SITTING);
    }

    public void setSitting(boolean sitting) {
        entityData.set(DATA_SITTING, sitting);
        if (sitting) getNavigation().stop();
    }

    public boolean isSaddled() {
        return entityData.get(DATA_SADDLED);
    }

    public boolean isTame() {
        return owner != null;
    }

    public boolean isOwnedBy(Player ownerPlayer) {
        return owner != null && owner.equals(ownerPlayer.getUUID());
    }

    public boolean isOrderedToSit() {
        return stay;
    }

    public void setOrderedToSit(boolean orderedToSit) {
        stay = orderedToSit;
        if (orderedToSit) setSitting(true);
    }

    public boolean isInSittingPose() {
        return isSitting();
    }

    public void setInSittingPose(boolean sitting) {
        setSitting(sitting);
    }

    public void tame(Player tamer) {
        owner = tamer.getUUID();
    }

    public BabyCarryType babyCarryType() {
        String id = species().id();
        if (Set.of("red_kangaroo", "wallaby", "koala", "wombat", "opossum",
                "tasmanian_devil").contains(id)) return BabyCarryType.POUCH;
        if (Set.of("chimpanzee", "gorilla", "orangutan", "mandrill", "howler_monkey",
                "spider_monkey", "lemur", "sloth", "binturong").contains(id)) return BabyCarryType.CLING_BACK;
        if (Set.of("mute_swan", "mallard_duck", "emperor_penguin", "king_penguin",
                "adelie_penguin", "otter", "hippo", "saltwater_crocodile",
                "american_alligator").contains(id)) return BabyCarryType.SWIM_RIDE;
        return BabyCarryType.FOLLOW_MOM;
    }

    public void setSaddled(boolean saddled) {
        entityData.set(DATA_SADDLED, saddled);
    }

    public boolean isRideable() {
        return SpeciesStats.of(species().id(), species()).rideable();
    }

    public Species species() {
        return Species.byId(BuiltInRegistries.ENTITY_TYPE.getKey(getType()).getPath());
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new BabyCarryAndFollowGoal(this));
        goalSelector.addGoal(2, new Goal() {
            { setFlags(java.util.EnumSet.of(Goal.Flag.MOVE)); }
            @Override public boolean canUse() { return stay || isSitting(); }
            @Override public void start() { getNavigation().stop(); }
        });
        goalSelector.addGoal(7, new Goal() {
            private int restTicks;
            { setFlags(java.util.EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK)); }
            @Override public boolean canUse() {
                return owner == null && !isSitting() && !isVehicle() && onGround()
                        && random.nextInt(1600) == 0;
            }
            @Override public boolean canContinueToUse() { return restTicks > 0 && owner == null && onGround(); }
            @Override public void start() {
                restTicks = 80 + random.nextInt(160);
                setSitting(true);
                getNavigation().stop();
            }
            @Override public void tick() { restTicks--; }
            @Override public void stop() { if (owner == null) setSitting(false); }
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
    public boolean isPushedByFluid() {
        return !species().aquatic();
    }

    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof net.minecraft.world.entity.player.Player player
                && isSaddled() ? player : null;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scaleFactor) {
        if (passenger instanceof LivingEntity living && living.isBaby()) {
            BabyCarryType carry = babyCarryType();
            if (carry == BabyCarryType.POUCH) {
                float yRotRad = yBodyRot * Mth.DEG_TO_RAD;
                double forward = 0.38D * scaleFactor;
                return new Vec3(-Math.sin(yRotRad) * forward,
                        dimensions.height() * 0.36D * scaleFactor,
                        Math.cos(yRotRad) * forward);
            }
            if (carry == BabyCarryType.CLING_BACK || carry == BabyCarryType.SWIM_RIDE) {
                float yRotRad = yBodyRot * Mth.DEG_TO_RAD;
                double back = (carry == BabyCarryType.CLING_BACK ? -0.18D : -0.12D) * scaleFactor;
                return new Vec3(-Math.sin(yRotRad) * back,
                        dimensions.height() * (carry == BabyCarryType.CLING_BACK ? 0.72D : 0.58D) * scaleFactor,
                        Math.cos(yRotRad) * back);
            }
            if (carry == BabyCarryType.FOLLOW_MOM) {
                return new Vec3(0, dimensions.height() * 0.18D * scaleFactor, -0.55D * scaleFactor);
            }
        }
        return new Vec3(0.0, species().riderSeatHeight() * scaleFactor, 0.0);
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (getControllingPassenger() instanceof net.minecraft.world.entity.player.Player rider) {
            setYRot(rider.getYRot());
            yRotO = getYRot();
            setXRot(rider.getXRot() * 0.35F);
            yBodyRot = getYRot();
            yHeadRot = getYRot();
            float strafe = rider.xxa * 0.5F;
            float forward = rider.zza;
            if (forward < 0) forward *= 0.25F;
            if (isSitting()) setSitting(false);
            if (mountJumpPending && onGround()) {
                jumpFromGround();
                setDeltaMovement(getDeltaMovement().multiply(1, 0, 1)
                        .add(0, mountJumpStrength * species().jumpStrength(), 0));
                mountJumpPending = false;
            }
            super.travel(new Vec3(strafe, travelVector.y, forward));
            return;
        }
        super.travel(travelVector);
    }

    @Override
    public void onPlayerJump(int heldJumpStrength) {
        mountJumpStrength = net.minecraft.util.Mth.clamp(heldJumpStrength / 100.0F, 0.1F, 1.0F);
        mountJumpPending = true;
    }

    @Override
    public boolean canJump() {
        return isSaddled() && isRideable() && onGround();
    }

    @Override
    public void handleStartJump(int height) {
        if (canJump()) mountJumpPending = true;
    }

    @Override
    public void handleStopJump() {
        mountJumpPending = false;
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
        if (!isBaby() && owner == null && isFood(stack)) {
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
                    tame(player);
                    setOrderedToSit(true);
                    setInSittingPose(true);
                    navigation.stop();
                    level().broadcastEntityEvent(this, (byte) 7);
                } else {
                    level().broadcastEntityEvent(this, (byte) 6);
                }
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        tamed ? "Tamed!" : "Not tamed yet, keep feeding"), true);
            }
            return net.minecraft.world.InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (isTame() && isOwnedBy(player) && isRideable() && stack.is(Items.SADDLE)) {
            if (!isSaddled()) {
                if (!level().isClientSide) {
                    if (!player.getAbilities().instabuild) stack.shrink(1);
                    setSaddled(true);
                    playSound(SoundEvents.PIG_SADDLE, 0.8F, 1.0F);
                }
                return net.minecraft.world.InteractionResult.sidedSuccess(level().isClientSide);
            }
        }
        if (isTame() && isOwnedBy(player) && isSaddled() && !isVehicle()
                && !player.isShiftKeyDown() && !isFood(stack)) {
            if (!level().isClientSide) {
                setOrderedToSit(false);
                setInSittingPose(false);
                player.startRiding(this);
            }
            return net.minecraft.world.InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (isTame() && isOwnedBy(player) && hand == net.minecraft.world.InteractionHand.MAIN_HAND
                && !stack.is(Items.SADDLE) && !isFood(stack) && !isVehicle()) {
            if (!level().isClientSide) {
                boolean nextSit = !isOrderedToSit();
                setOrderedToSit(nextSit);
                setInSittingPose(nextSit);
                navigation.stop();
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        nextSit ? "Lying down / sitting" : "Following you"), true);
            }
            return net.minecraft.world.InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!isBaby()) {
            if (owner != null && owner.equals(player.getUUID()) && isRideable()
                    && stack.is(Items.SADDLE)) {
                if (!level().isClientSide && !isSaddled()) {
                    if (!player.getAbilities().instabuild) stack.shrink(1);
                    setSaddled(true);
                    playSound(SoundEvents.PIG_SADDLE, 0.8F, 1.0F);
                }
                return net.minecraft.world.InteractionResult.sidedSuccess(level().isClientSide);
            }
            if (owner != null && owner.equals(player.getUUID()) && isSaddled() && !isVehicle()
                    && !player.isShiftKeyDown() && !isFood(stack)) {
                if (!level().isClientSide) {
                    setSitting(false);
                    player.startRiding(this);
                }
                return net.minecraft.world.InteractionResult.sidedSuccess(level().isClientSide);
            }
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
            if (!level().isClientSide && hand == net.minecraft.world.InteractionHand.MAIN_HAND
                    && player.getUUID().equals(owner) && !stack.is(Items.SADDLE) && !isFood(stack) && !isVehicle()) {
                stay = !stay;
                setSitting(stay);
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
        tag.putBoolean("Sitting", isSitting());
        tag.putBoolean("Saddled", isSaddled());
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) owner = tag.getUUID("Owner");
        stay = tag.getBoolean("Stay");
        setSitting(tag.getBoolean("Sitting"));
        setSaddled(tag.getBoolean("Saddled"));
    }

    private static final class BabyCarryAndFollowGoal extends Goal {
        private final WildAnimal baby;
        private WildAnimal mother;
        private int rescanTicks;

        private BabyCarryAndFollowGoal(WildAnimal baby) {
            this.baby = baby;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return baby.isBaby();
        }

        @Override
        public boolean canContinueToUse() {
            return baby.isBaby();
        }

        @Override
        public void tick() {
            if (((baby.tickCount + baby.getId()) % 15) != 0) return;
            if (--rescanTicks <= 0) {
                mother = baby.level().getEntitiesOfClass(WildAnimal.class,
                        baby.getBoundingBox().inflate(12),
                        candidate -> candidate != baby
                                && candidate.getType() == baby.getType()
                                && !candidate.isBaby()).stream()
                        .min(java.util.Comparator.comparingDouble(baby::distanceToSqr))
                        .orElse(null);
                rescanTicks = 20;
            }
            if (mother == null || !mother.isAlive()) return;
            BabyCarryType carry = baby.babyCarryType();

            if (carry == BabyCarryType.POUCH || carry == BabyCarryType.CLING_BACK
                    || carry == BabyCarryType.SWIM_RIDE) {
                boolean motherResting = mother.isSitting();
                boolean motherMovingFast = mother.getDeltaMovement().lengthSqr() > 0.055D;
                boolean dangerNear = !baby.level().getEntitiesOfClass(LivingEntity.class,
                        baby.getBoundingBox().inflate(carry == BabyCarryType.POUCH ? 8 : 5),
                        entity -> entity != mother && entity != baby
                                && (entity instanceof net.minecraft.world.entity.monster.Monster
                                || entity instanceof Player)).isEmpty();
                boolean shouldRide = !motherResting && (carry == BabyCarryType.POUCH
                        ? motherMovingFast || dangerNear
                        : motherMovingFast || !dangerNear);
                if (shouldRide) {
                    if (!baby.isPassenger() && baby.distanceTo(mother) < 5) baby.startRiding(mother);
                } else if (baby.isPassenger() == (motherResting || dangerNear)) {
                    baby.stopRiding();
                }
                if (baby.isPassenger()) {
                    baby.getNavigation().stop();
                    return;
                }
            }

            double distance = baby.distanceToSqr(mother);
            if (distance > 16) baby.getNavigation().moveTo(mother, mother.getSpeed() + 0.35);
            else if (distance < 4) baby.getNavigation().stop();
            baby.getLookControl().setLookAt(mother, 30, 30);
        }
    }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource source) {
        if (isSaddled() && !level().isClientSide) {
            spawnAtLocation(Items.SADDLE);
            setSaddled(false);
        }
        super.die(source);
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
