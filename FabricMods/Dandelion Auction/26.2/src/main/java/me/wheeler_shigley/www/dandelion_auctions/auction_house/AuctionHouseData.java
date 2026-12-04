package me.wheeler_shigley.www.dandelion_auctions.auction_house;

import me.wheeler_shigley.www.dandelion_auctions.api.helper.PlayerHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.*;

import static me.wheeler_shigley.www.dandelion_auctions.DandelionAuctions.ERROR_MESSAGE_STYLE;

public class AuctionHouseData {
    public final LinkedList<AuctionHouseItem> INACTIVE_LISTINGS = new LinkedList<>();
    public final LinkedList<AuctionHouseItem> ACTIVE_LISTINGS   = new LinkedList<>();
    public final LinkedList<AuctionHouseItem> EXPIRED_LISTINGS  = new LinkedList<>();

    private transient final ArrayDeque<AuctionInteraction> INTERACTION_QUEUE = new ArrayDeque<>();
    private transient final Set<UUID> LOCKED_ACCOUNTS = new HashSet<>();
    private transient final MinecraftServer server;

    public AuctionHouseData(final MinecraftServer server) {
        this.server = server;
    }

    public boolean wouldAccept(AuctionInteraction interaction) {
        ServerPlayer player = PlayerHelper.getServerPlayer(
            interaction.getActor().getUUID(),
            server
        );
        if(player == null) {
            return false;
        }

        //limit players to one interaction per tick
        if(
            LOCKED_ACCOUNTS.contains( interaction.getActor().getUUID() )
        ) {
            player.sendSystemMessage(
                Component.translatable("dandelion_actions.rate_limit").withStyle(ERROR_MESSAGE_STYLE)
            );
            return false;
        }
        if(
            interaction.getType().equals(AuctionInteraction.Type.LIST)
            && 10 <= AuctionHouseSave.getListingCountOf( interaction.getActor().getUUID() ) //TODO
        ) {
            player.sendSystemMessage(
                Component.translatable("dandelion_actions.listing_limit").withStyle(ERROR_MESSAGE_STYLE)
            );
            return false;
        }

        return true;
    }

    public boolean addInteraction(AuctionInteraction interaction) {
        return addInteraction(interaction, false);
    }
    public boolean addInteraction(AuctionInteraction interaction, boolean verify) {
        //limit players to one interaction per tick
        if( verify && !wouldAccept(interaction) ) {
            return false;
        }

        if( interaction.getType().equals(AuctionInteraction.Type.LIST) ) {
            INACTIVE_LISTINGS.add( interaction.getListing() );
        }

        INTERACTION_QUEUE.offer(interaction);
        LOCKED_ACCOUNTS.add( interaction.getActor().getUUID() );
        return true;
    }

    public boolean isResolved() {
        return INTERACTION_QUEUE.isEmpty();
    }
    public AuctionInteraction pop() {
        AuctionInteraction interaction = INTERACTION_QUEUE.pop();
        LOCKED_ACCOUNTS.remove( interaction.getActor().getUUID() );
        return interaction;
    }
}
