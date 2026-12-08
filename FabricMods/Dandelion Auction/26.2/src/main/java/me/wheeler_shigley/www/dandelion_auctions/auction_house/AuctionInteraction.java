package me.wheeler_shigley.www.dandelion_auctions.auction_house;

import me.wheeler_shigley.www.dandelion_auctions.api.EconomyValue;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class AuctionInteraction {
    private final ServerPlayer actor;
    private final AuctionHouseItem listing;
    private final Type type;

    public AuctionInteraction(final ServerPlayer actor, final AuctionHouseItem listing, final Type type) {
        this.actor = actor;
        this.listing = listing;
        this.type = type;
    }
    public AuctionInteraction(final ServerPlayer actor, final ItemStack listing, final EconomyValue value) {
        this.actor = actor;
        this.listing = new AuctionHouseItem(actor.getUUID(), listing, value);
        this.type = Type.LIST;
    }

    public ServerPlayer getActor() {
        return actor;
    }
    public AuctionHouseItem getListing() {
        return listing;
    }
    public Type getType() {
        return type;
    }

    public enum Type {
        LIST,
        PURCHASE,
        DELIST
    }
}
