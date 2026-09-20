package net.valiantenvoy.terriblelizards.entity.ai;

public interface LeapingMob {

    boolean isLeaping();

    void setLeaping(boolean leaping);

    default void onLeap() {
        this.setLeaping(true);
    }
}