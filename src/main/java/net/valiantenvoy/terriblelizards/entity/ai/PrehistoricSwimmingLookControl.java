package net.valiantenvoy.terriblelizards.entity.ai;

import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.valiantenvoy.terriblelizards.entity.PrehistoricMob;

public class PrehistoricSwimmingLookControl extends SmoothSwimmingLookControl {

    protected final PrehistoricMob mob;

    public PrehistoricSwimmingLookControl(PrehistoricMob mob, int maxYRotFromCenter) {
        super(mob, maxYRotFromCenter);
        this.mob = mob;
    }

}