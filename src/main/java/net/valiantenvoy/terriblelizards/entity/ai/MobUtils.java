package net.valiantenvoy.terriblelizards.entity.ai;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

public class MobUtils {
    public static void travelInWater(PathfinderMob mob, Vec3 travelVector) {
        mob.moveRelative(mob.getSpeed(), travelVector);
        mob.move(MoverType.SELF, mob.getDeltaMovement());
        mob.setDeltaMovement(mob.getDeltaMovement().scale(0.9D));
        if (mob.horizontalCollision && mob.isEyeInFluid(FluidTags.WATER) && mob.isPathFinding()) {
            mob.setDeltaMovement(mob.getDeltaMovement().add(0.0, 0.005, 0.0));
        }
    }
}
