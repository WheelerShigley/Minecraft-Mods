package me.wheeler_shigley.www.dandelion_auctions.auction_house;

import eu.pb4.common.economy.api.CommonEconomy;
import eu.pb4.common.economy.api.EconomyAccount;
import eu.pb4.common.economy.api.EconomyTransaction;
import me.wheeler_shigley.www.dandelion_auctions.api.EconomyValue;
import me.wheeler_shigley.www.dandelion_auctions.api.configuration.Savable;
import me.wheeler_shigley.www.dandelion_auctions.api.helper.PermissionHelper;
import me.wheeler_shigley.www.dandelion_auctions.menu.AuctionHouseMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.math.BigInteger;
import java.time.Instant;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

import static me.wheeler_shigley.www.dandelion_auctions.DandelionAuctions.*;

public class AuctionHouse implements Savable<AuctionHouseData> {
    private AuctionHouseData data = new AuctionHouseData();

    public List<AuctionHouseItem> getActiveItems() {
        return data.ACTIVE_LISTINGS;
    }

    public void tick() {
        //resolve interactions
        while( !data.isResolved() ) {
            AuctionInteraction interaction = data.pop();
            assert interaction != null;

            if( interaction.getType().equals(AuctionInteraction.Type.LIST) ) {
                //handled later in the tick
                continue;
            }
            if( interaction.getType().equals(AuctionInteraction.Type.DELIST) ) {
                delist(interaction);
            }
            if( interaction.getType().equals(AuctionInteraction.Type.PURCHASE) ) {
                ServerPlayer player = interaction.getActor();
                if(player == null) {
                    LOGGER.error("Player not found for purchase-interaction! {}", interaction);
                    continue;
                }

                boolean attemptPurchase = !player.getUUID().equals(
                    interaction.getListing().getOwner()
                );
                if(attemptPurchase) {
                    BigInteger value = interaction.getListing().getValue().getAmount();
                    EconomyAccount account = CommonEconomy.getAccount(
                        player,
                        interaction.getListing().getValue().getCurrencyIdentifier()
                    );
                    if(account == null) {
                        sendErrorMessage(player, "dandelion_auctions.no_account");
                        return;
                    }
                    EconomyTransaction transaction = account.decreaseBalance(value);
                    if( transaction.isFailure() ) {
                        sendErrorMessage(player, "dandelion_auctions.insufficient_funds");
                        return;
                    }

                    ItemStack resolution = popItem( interaction.getListing() );
                    interaction.getActor().addItem(resolution);
                } else {
                    delist(interaction);
                }
            }
        }

        //expire items
        List<AuctionHouseItem> expiredItems = new LinkedList<>();
        for(AuctionHouseItem listing : data.ACTIVE_LISTINGS) {
            if( Instant.now().isAfter( listing.getExpiryTime() ) ) {
                expiredItems.add(listing);
            }
        }
        for(AuctionHouseItem expiredItem : expiredItems) {
            data.ACTIVE_LISTINGS.remove(expiredItem);
            data.EXPIRED_LISTINGS.add(expiredItem);
        }

        //transition inactive listings to active
        for(AuctionHouseItem item : data.INACTIVE_LISTINGS) {
            if( item.getStack().isEmpty() ) {
                //TODO: error-state message
                continue;
            }
            //TODO: cleanup
            pushItem( item.getOwner(), item.getStack(), item.getValue() );
        }
        data.INACTIVE_LISTINGS.clear();

        //update all instances
        AuctionHouseMenu.updateAll();
    }

    private void delist(AuctionInteraction interaction) {
        if( !interaction.getActor().getUUID().equals(
                interaction.getListing().getOwner()
        )
        ) {
            //TODO: error message
            return;
        }

        ItemStack resolution = popItem( interaction.getListing() );
        interaction.getActor().sendSystemMessage(
            Component.translatable(
                "dandelion_auctions.delist",
                resolution.getDisplayName()
            ).withColor(TextColor.YELLOW)
        );
        interaction.getActor().addItem(resolution);
    }

    private ItemStack popItem(final AuctionHouseItem desiredItem) {
        for(AuctionHouseItem item : data.ACTIVE_LISTINGS) {
            if( desiredItem.equals(item) ) {
                //TODO: attempt payment w/ error-handled + messaged
                //TODO: prevent self-purchase-ing
                ItemStack copy = item.getStack().copy();
                data.ACTIVE_LISTINGS.remove(item);
                return copy;
            }
        }
        //TODO: not found (error message)
        return ItemStack.EMPTY;
    }

    private void pushItem(final UUID owner, final ItemStack stack, final EconomyValue value) {
        int owners_listings = AuctionHouseSave.getListingCountOf(owner);
        int owners_limit    = PermissionHelper.getMaximumListingCount(owner);
        if(owners_limit <= owners_listings) {
            //TODO: rejection-reason(s)
            return;
        }

        data.ACTIVE_LISTINGS.add(
            new AuctionHouseItem(owner, stack, value)
        );
    }

    public final List<AuctionHouseItem> getListingsOf(final UUID user) {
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
