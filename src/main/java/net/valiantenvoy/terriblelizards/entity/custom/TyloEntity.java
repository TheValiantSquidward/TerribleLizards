package net.valiantenvoy.terriblelizards.entity.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidType;
import net.valiantenvoy.terriblelizards.entity.PrehistoricAquaticMob;
import net.valiantenvoy.terriblelizards.entity.PrehistoricFlyingMob;
import net.valiantenvoy.terriblelizards.entity.PrehistoricMob;
import net.valiantenvoy.terriblelizards.entity.ai.*;
import net.valiantenvoy.terriblelizards.entity.client.SmoothAnimationState;
import org.jetbrains.annotations.Nullable;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class TyloEntity extends PrehistoricAquaticMob implements LeapingMob {

    private static final EntityDataAccessor<Boolean> LEAPING = SynchedEntityData.defineId(TyloEntity.class, EntityDataSerializers.BOOLEAN);

    private static final float MAX_TILT = 45.0F;
    private static final float MAX_ROLL = 15.0F;
    private static final float ROLL_PER_YAW = 1.0F;
    private static final float MAX_TAIL_YAW = 60.0F;
    private static final float TAIL_YAW_MULTIPLIER = 0.4F;

    private static final int IDLE_TONGUE = 1;
    private static final int IDLE_YAWN = 2;
    private static final int IDLE_NIP = 3;

    private int biteCooldown = 0;




    public final SmoothAnimationState leapAnimationState = new SmoothAnimationState();
    public final SmoothAnimationState attack1AnimationState = new SmoothAnimationState(1.0F);
    public final SmoothAnimationState attack2AnimationState = new SmoothAnimationState(1.0F);
    public final SmoothAnimationState tongueAnimationState = new SmoothAnimationState(1.0F);
    public final SmoothAnimationState yawnAnimationState = new SmoothAnimationState(1.0F);
    public final SmoothAnimationState nip1AnimationState = new SmoothAnimationState(1.0F);
    public final SmoothAnimationState nip2AnimationState = new SmoothAnimationState(1.0F);

    private boolean attackAlt = false;
    private boolean nipAlt = false;

    public TyloEntity(EntityType<? extends PrehistoricAquaticMob> entityType, Level level) {
        super(entityType, level);
        this.setPathfindingMalus(PathType.WATER_BORDER, 16.0F);
        this.moveControl = new PrehistoricSwimmingMoveControl(this, 45, 5, 0.02F, 0.1F);
        this.lookControl = new PrehistoricSwimmingLookControl(this, 5);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 120.0D)
                .add(Attributes.MOVEMENT_SPEED, 1.0F)
                .add(Attributes.ATTACK_DAMAGE, 11.0F)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.75D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return null;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LEAPING, false);
    }

    @Override
    public void setLeaping(boolean leaping) {
        this.entityData.set(LEAPING, leaping);
    }
    @Override
    public boolean isLeaping() {
        return entityData.get(LEAPING);
    }

  //  @Override
  //  public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
  //      if (IDLE_STATE.equals(key)) {
  //          if (this.getIdleState() == IDLE_NIP) {
  //              this.nipAlt = this.getRandom().nextBoolean();
  //          }
  //      }
  //  }

    // region behavior
    @Override
    protected void registerGoals() {

     //   this.goalSelector.addGoal(3, new TyloAttackGoal(this));
        this.goalSelector.addGoal(5, new PrehistoricSwimGoal(this, 1.0D, 20, 30, 15, 3, true));
     //   this.goalSelector.addGoal(6, new AquaticLeapGoal(this, 10, 1.0D, 0.9D));
     //   this.goalSelector.addGoal(7, new IdleAnimationGoal(this, 40, 1, false, 0.001F, this::canPlayIdles));
     //   this.goalSelector.addGoal(7, new IdleAnimationGoal(this, 60, 2, false, 0.001F, this::canPlayIdles));
     //   this.goalSelector.addGoal(7, new IdleAnimationGoal(this, 20, 3, false, 0.001F, this::canPlayIdles));

        this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
     //   this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 100, true, false, entity -> entity.getType().is(UP2EntityTags.PROGNATHODON_FIGHT_TARGETS)) {
     //       @Override
     //       public boolean canUse() {
     //           return super.canUse() && TyloEntity.this.isInWaterOrBubble();
     //       }
     //   });
     //   this.targetSelector.addGoal(2, new PrehistoricNearestAttackableTargetGoal<>(this, LivingEntity.class, 400, true, true, entity -> entity.getType().is(UP2EntityTags.PROGNATHODON_TARGETS)) {
     //       @Override
     //       public boolean canUse() {
     //           return super.canUse() && TyloEntity.this.isInWaterOrBubble();
     //       }
     //   });
     //   this.targetSelector.addGoal(3, new PrehistoricNearestAttackableTargetGoal<>(this, Player.class, 400, true, true, this::canAttack) {
     //       @Override
     //       public boolean canUse() {
     //           return super.canUse() && TyloEntity.this.isInWaterOrBubble();
     //       }
     //   });
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new SmoothWaterNavigation(this, level, true);
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isEffectiveAi() && this.isInWater()) {
            MobUtils.travelInWater(this, travelVector);
        } else {
            super.travel(travelVector);
        }
    }

    @Override
    public boolean isPushable() {
        return !this.isInWater();
    }

    @Override
    public boolean shouldFlop() {
        return false;
    }

    @Override
    protected boolean shouldUseShallowNavigation() {
        return true;
    }

    @Override
    public float getAgeScale() {
        return this.isBaby() ? 0.25F : 1.0F;
    }

    @Override
    protected void handleAirSupply(int airSupply) {
    }

    @Override
    public void tick() {
        super.tick();
        this.tickRotations(MAX_TILT, MAX_ROLL, ROLL_PER_YAW);
     //   this.tickTailYaw(MAX_TAIL_YAW, TAIL_YAW_MULTIPLIER);
    }



    @Override
    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(2);
    }



   // @Override
   // public void setupAnimationStates() {
   //     this.swimIdleAnimationState.animateWhen(this.isInWaterOrBubble() && !this.isLeaping(), this.tickCount);
   //     this.flopAnimationState.animateWhen(!this.isInWaterOrBubble() && !this.isLeaping(), this.tickCount);
   //     this.leapAnimationState.animateWhen(this.isLeaping(), this.tickCount);
   //     this.attack1AnimationState.animateWhen(this.getPose() == UP2Poses.ATTACKING.get() && !this.attackAlt, this.tickCount);
   //     this.attack2AnimationState.animateWhen(this.getPose() == UP2Poses.ATTACKING.get() && this.attackAlt, this.tickCount);
   //     this.tongueAnimationState.animateWhen(this.getIdleState() == IDLE_TONGUE, this.tickCount);
   //     this.yawnAnimationState.animateWhen(this.getIdleState() == IDLE_YAWN, this.tickCount);
   //     this.nip1AnimationState.animateWhen(this.getIdleState() == IDLE_NIP && !this.nipAlt, this.tickCount);
   //     this.nip2AnimationState.animateWhen(this.getIdleState() == IDLE_NIP && this.nipAlt, this.tickCount);
   // }

    @Override
    public void calculateEntityAnimation(boolean includeHeight) {
        float f = (float) Mth.length(this.getX() - this.xo, this.isInWater() ? this.getY() - this.yo : 0.0D, this.getZ() - this.zo);
        if (this.isBaby()) {
            this.updateWalkAnimation(f * 0.5F);
        } else {
            this.updateWalkAnimation(f);
        }
    }

    @Override
    protected void updateWalkAnimation(float partialTick) {
        float f = Math.min(partialTick * 20.0F, 1.0F);
        this.walkAnimation.update(f, 0.4F);
    }



    public boolean canPlayIdles(Entity entity) {
        return entity.isInWaterOrBubble();
    }


    @Override
    public boolean isFood(ItemStack itemStack) {
        return false;
    }
}