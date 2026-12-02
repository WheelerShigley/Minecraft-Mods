package me.wheeler_shigley.www.dandelion_auctions.auction_house;

import com.google.common.reflect.TypeToken;
import me.wheeler_shigley.www.dandelion_auctions.api.Codec;

import java.lang.reflect.Type;

public class AuctionHouseSave implements Codec<AuctionHouse, AuctionHouseData> {
    public static final AuctionHouseSave INSTANCE = new AuctionHouseSave();
    public static final AuctionHouse DATA = INSTANCE.load();

    @Override
    public AuctionHouse getDefaultCodec() {
        return getEmptyData();
    }

    @Override
    public AuctionHouse getEmptyData() {
        return new AuctionHouse();
    }

    @Override
    public AuctionHouse getInstanceData() {
        return DATA;
    }

    @Override
    public Type getDataType() {
        return new TypeToken<AuctionHouseData>() {}.getType();
    }

    @Override
    public String getConfigName() {
        return "dandelion_auction.json";
    }
}
