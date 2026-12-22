package com.massh.masshology.entity.cabrunu;

import com.google.common.collect.ImmutableList;
import com.massh.masshology.ModBlocks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.entity.ai.Brain;
import com.mojang.serialization.Dynamic;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class CabrunuEntity extends Animal implements Shearable, GeoEntity {
    public CabrunuEntity(EntityType<? extends CabrunuEntity> entityType, Level level) {
        super(entityType, level);
    }

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.farfrost_goat.idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("animation.farfrost_goat.walk");

    protected static final ImmutableList<SensorType<? extends Sensor<? super CabrunuEntity>>> SENSOR_TYPES =
            ImmutableList.of(SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_PLAYERS, SensorType.HURT_BY ,SensorType.NEAREST_ADULT,SensorType.FOOD_TEMPTATIONS);

    protected static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES =
            ImmutableList.of(MemoryModuleType.LOOK_TARGET, MemoryModuleType.WALK_TARGET, MemoryModuleType.PATH,
                    MemoryModuleType.RAM_COOLDOWN_TICKS, MemoryModuleType.RAM_TARGET,
                    MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS, MemoryModuleType.LONG_JUMP_MID_JUMP,
                    MemoryModuleType.NEAREST_VISIBLE_ADULT,
                    MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
                    MemoryModuleType.BREED_TARGET,
                    MemoryModuleType.IS_PANICKING, MemoryModuleType.TEMPTATION_COOLDOWN_TICKS,
                    MemoryModuleType.IS_TEMPTED, MemoryModuleType.TEMPTING_PLAYER, MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
                    MemoryModuleType.HURT_BY);

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.2F);
    }
    protected Brain.Provider<CabrunuEntity> brainProvider() {
        return Brain.provider(MEMORY_TYPES, SENSOR_TYPES);
    }

    protected Brain<?> makeBrain(Dynamic<?> dynamic) {
        return CabrunuAi.makeBrain(this.brainProvider().makeBrain(dynamic));
    }
    @Override
    public Brain<CabrunuEntity> getBrain() {
        return (Brain<CabrunuEntity>) super.getBrain();
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        ProfilerFiller profilerfiller = Profiler.get();
        profilerfiller.push("cabrunuBrain");
        this.getBrain().tick(level, this);
        profilerfiller.pop();
        profilerfiller.push("cabrunuActivityUpdate");
        CabrunuAi.updateActivity(this);
        profilerfiller.pop();
        super.customServerAiStep(level);
    }
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor p_149365_, DifficultyInstance p_149366_, EntitySpawnReason p_360901_, @Nullable SpawnGroupData p_149368_) {
        RandomSource randomsource = p_149365_.getRandom();
        CabrunuAi.initMemories(this, randomsource);
        return super.finalizeSpawn(p_149365_, p_149366_, p_360901_, p_149368_);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(ModBlocks.MUSGO_GLACIAL_ITEM.get());
    }
    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return null;
    }

    @Override
    public void shear(ServerLevel serverLevel, SoundSource soundSource, ItemStack itemStack) {

    }

    @Override
    public boolean readyForShearing() {
        return false;
    }
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("movement", 5, state -> {
            if (state.isMoving()) {
                return state.setAndContinue(WALK_ANIM);
            }
            return state.setAndContinue(IDLE_ANIM);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}

