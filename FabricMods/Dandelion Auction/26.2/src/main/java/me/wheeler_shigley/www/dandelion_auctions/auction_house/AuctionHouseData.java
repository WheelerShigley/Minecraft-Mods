package me.wheeler_shigley.www.dandelion_auctions.auction_house;

import java.util.*;

public class AuctionHouseData {
    public final LinkedList<AuctionHouseItem> INACTIVE_LISTINGS = new LinkedList<>();
    public final LinkedList<AuctionHouseItem> ACTIVE_LISTINGS   = new LinkedList<>();
    public final LinkedList<AuctionHouseItem> EXPIRED_LISTINGS  = new LinkedList<>();

    private transient final ArrayDeque<AuctionInteraction> INTERACTION_QUEUE = new ArrayDeque<>();
    private transient final Set<UUID> LOCKED_ACCOUNTS = new HashSet<>();

    public boolean wouldAccept(AuctionInteraction interaction) {
        //limit players to one interaction per tick
        if(  LOCKED_ACCOUNTS.contains( interaction.getActor().getUUID() )  ) {
            //TODO: message player
            return false;
        }
        return true;
    }

    public boolean addInteraction(AuctionInteraction interaction) {
        //limit players to one interaction per tick
        if( !wouldAccept(interaction) ) {
            return false;
        }

        if( interaction.getType().equals(AuctionInteraction.Type.PUSH) ) {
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
