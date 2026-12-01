package me.wheeler_shigley.www.dandelion_auctions.configuration;

import me.wheeler_shigley.www.dandelion_auctions.api.Savable;
import me.wheeler_shigley.www.dandelion_auctions.menu.AuctionHouseMenu;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

public class AuctionHouse implements Savable<AuctionHouseData> {
    private AuctionHouseData data = new AuctionHouseData();

    public List<AuctionHouseItem> getActiveItems() {
        return data.ACTIVE_LISTINGS;
    }

    public ItemStack popItem(AuctionHouseItem desiredItem) {
        for(AuctionHouseItem item : data.ACTIVE_LISTINGS) {
            if( desiredItem.equals(item) ) {
                //TODO: attempt payment w/ error-handled + messaged
                //TODO: prevent self-purchase-ing
                ItemStack copy = item.getStack().copy();
                data.ACTIVE_LISTINGS.remove(item);
                AuctionHouseMenu.updateAll();
                return copy;
            }
        }
        //TODO: not found (error message)
        return ItemStack.EMPTY;
    }

    public boolean pushItem(UUID owner, ItemStack stack) {
        //TODO: dynamic-limits
        int owners_listings = getListingsOf(owner).size();
        if(10 <= owners_listings) {
            //TODO: rejection-reason(s)
            return false;
        }

        data.ACTIVE_LISTINGS.add(
            new AuctionHouseItem(owner, stack)
        );
        AuctionHouseMenu.updateAll();
        return true;
    }

    public List<AuctionHouseItem> getListingsOf(UUID user) {
        List<AuctionHouseItem> list = new LinkedList<>();
        for(AuctionHouseItem item : data.ACTIVE_LISTINGS) {
            if( item.getOwner().equals(user) ) {
                list.add(item);
            }
        }
        for(AuctionHouseItem item : data.EXPIRED_LISTINGS) {
            if( item.getOwner().equals(user) ) {
                list.add(item);
            }
        }
        return list;
    }

    @Override
    public AuctionHouseData getData() {
        return data;
    }

    @Override
    public void setData(AuctionHouseData data) {
        this.data = data;
    }
}
