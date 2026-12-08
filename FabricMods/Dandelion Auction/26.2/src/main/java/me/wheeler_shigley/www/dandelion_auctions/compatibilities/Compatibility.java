package me.wheeler_shigley.www.dandelion_auctions.compatibilities;

public abstract class Compatibility {
    public static Compatibility INSTANCE;

    public Compatibility() {
        INSTANCE = this;
    }

    public abstract boolean isLoaded();
}
