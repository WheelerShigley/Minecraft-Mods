package me.wheeler_shigley.www.dandelion_auctions.auction_house;

import com.google.common.reflect.TypeToken;
import me.wheeler_shigley.www.dandelion_auctions.api.Codec;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;

import java.lang.reflect.Type;
import java.util.UUID;

public class AuctionHouseSave implements Codec<AuctionHouse, AuctionHouseData> {
    public static final AuctionHouseSave INSTANCE = new AuctionHouseSave();
    public static AuctionHouse DATA;

    private static MinecraftServer server;

    public static void initialize(MinecraftServer server) {
        AuctionHouseSave.server = server;
        DATA = INSTANCE.load( server.registryAccess() );
    }

    public static int getListingCountOf(UUID owner) {
        return INSTANCE.getInstanceData().getListingsOf(owner).size();
    }

    @Override
    public AuctionHouse getDefaultCodec() {
        return getEmptyData();
    }

    @Override
    public AuctionHouse getEmptyData() {
        return new AuctionHouse(server);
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
