package me.wheeler_shigley.www.dandelion_auctions.auction_house;

import me.wheeler_shigley.www.dandelion_auctions.DandelionAuctions;
import me.wheeler_shigley.www.dandelion_auctions.api.helper.PermissionHelper;
import me.wheeler_shigley.www.dandelion_auctions.api.helper.PlayerHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.*;

import static me.wheeler_shigley.www.dandelion_auctions.DandelionAuctions.ERROR_MESSAGE_STYLE;

public class AuctionHouseData {
    public final LinkedList<AuctionHouseItem> INACTIVE_LISTINGS = new LinkedList<>();
    public final LinkedList<AuctionHouseItem> ACTIVE_LISTINGS   = new LinkedList<>();
    public final LinkedList<AuctionHouseItem> EXPIRED_LISTINGS  = new LinkedList<>();

    private static ArrayDeque<AuctionInteraction> INTERACTION_QUEUE;
    private static Set<UUID> LOCKED_ACCOUNTS;
    private static MinecraftServer server;

    public static void initialize(MinecraftServer server) {
        INTERACTION_QUEUE = new ArrayDeque<>();
        LOCKED_ACCOUNTS = new HashSet<>();
        AuctionHouseData.server = server;
    }

    public boolean wouldAccept(AuctionInteraction interaction) {
        UUID interactionOwnerIdentifier = interaction.getActor().getUUID();
        ServerPlayer player = PlayerHelper.getServerPlayer(interactionOwnerIdentifier, server);
        if(player == null) {
            return false;
        }

        //limit players to one interaction per tick
        if(
            LOCKED_ACCOUNTS != null
            && LOCKED_ACCOUNTS.contains(interactionOwnerIdentifier)
        ) {
            player.sendSystemMessage(
                Component.translatable("dandelion_actions.rate_limit").withStyle(ERROR_MESSAGE_STYLE)
            );
            return false;
        }

        int maximum_listing_count = PermissionHelper.getMaximumListingCount(interactionOwnerIdentifier);
        int current_listing_count = AuctionHouseSave.getListingCountOf(interactionOwnerIdentifier);
        if(
            interaction.getType().equals(AuctionInteraction.Type.LIST)
            && maximum_listing_count <= current_listing_count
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
        if(INTERACTION_QUEUE == null || LOCKED_ACCOUNTS == null) {
            DandelionAuctions.LOGGER.error("AuctionHouseData was not initialized for addition.");
            return false;
        }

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
        if(INTERACTION_QUEUE == null) {
            return true;
        }
        return INTERACTION_QUEUE.isEmpty();
    }
    public @Nullable AuctionInteraction pop() {
        if(INTERACTION_QUEUE == null || LOCKED_ACCOUNTS == null) {
            DandelionAuctions.LOGGER.error("AuctionHouseData was not initialized for pop.");
            return null;
        }

        AuctionInteraction interaction = INTERACTION_QUEUE.pop();
        LOCKED_ACCOUNTS.remove( interaction.getActor().getUUID() );
        return interaction;
    }
}
