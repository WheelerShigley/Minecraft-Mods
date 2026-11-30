package me.wheeler_shigley.www.dandelion_auctions.configuration;

import net.minecraft.world.item.ItemStack;

import java.time.Instant;
import java.util.UUID;

public class AuctionHouseItem {
    //TODO: expiry

    private final ItemStack stack;
    private final UUID owner;
    private final Instant creationTime;

    public AuctionHouseItem(UUID owner, ItemStack itemStack) {
        this.owner = owner;
        this.stack = itemStack;
        this.creationTime = Instant.now();
    }

    public final ItemStack getStack() {
        return this.stack;
    }
    public final UUID getOwner() {
        return this.owner;
    }
    public final Instant getCreationTime() {
        return this.creationTime;
    }

}