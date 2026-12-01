package me.wheeler_shigley.www.dandelion_auctions.configuration;

import me.wheeler_shigley.www.dandelion_auctions.menu.AuctionHouseMenu;

import java.time.Instant;
import java.util.LinkedList;
import java.util.List;

public class AuctionHouseData {
    public final List<AuctionHouseItem> ACTIVE_LISTINGS  = new LinkedList<>();
    public final List<AuctionHouseItem> EXPIRED_LISTINGS = new LinkedList<>();

    public void tick() {
        //TODO: lock?
        List<AuctionHouseItem> expiredItems = new LinkedList<>();
        for(AuctionHouseItem listing : ACTIVE_LISTINGS) {
            if( Instant.now().isAfter( listing.getExpiryTime() ) ) {
                expiredItems.add(listing);
            }
        }
        for(AuctionHouseItem expiredItem : expiredItems) {
            ACTIVE_LISTINGS.remove(expiredItem);
            EXPIRED_LISTINGS.add(expiredItem);
        }

        AuctionHouseMenu.updateAll();
    }
}
