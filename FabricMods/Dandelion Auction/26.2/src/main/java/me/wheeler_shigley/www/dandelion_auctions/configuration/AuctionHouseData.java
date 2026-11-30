package me.wheeler_shigley.www.dandelion_auctions.configuration;

import java.util.LinkedList;
import java.util.List;

public class AuctionHouseData {
    public final List<AuctionHouseItem> ACTIVE_LISTINGS  = new LinkedList<>();
    public final List<AuctionHouseItem> EXPIRED_LISTINGS = new LinkedList<>();
}
