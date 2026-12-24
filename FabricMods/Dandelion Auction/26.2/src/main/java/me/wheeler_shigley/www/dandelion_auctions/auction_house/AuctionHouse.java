package me.wheeler_shigley.www.dandelion_auctions.auction_house;

import eu.pb4.common.economy.api.CommonEconomy;
import eu.pb4.common.economy.api.EconomyAccount;
import eu.pb4.common.economy.api.EconomyTransaction;
import me.wheeler_shigley.www.dandelion_auctions.DandelionAuctions;
import me.wheeler_shigley.www.dandelion_auctions.api.configuration.Savable;
import me.wheeler_shigley.www.dandelion_auctions.api.helper.PermissionHelper;
import me.wheeler_shigley.www.dandelion_auctions.api.helper.PlayerHelper;
import me.wheeler_shigley.www.dandelion_auctions.history.HistorySave;
import me.wheeler_shigley.www.dandelion_auctions.menu.AuctionHouseMenu;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.time.Instant;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

import static me.wheeler_shigley.www.dandelion_auctions.DandelionAuctions.*;
import static me.wheeler_shigley.www.dandelion_auctions.api.MessageHelper.*;
import static me.wheeler_shigley.www.dandelion_auctions.api.helper.PlayerHelper.sendSound;

public class AuctionHouse implements Savable<AuctionHouseData> {
    private AuctionHouseData data = AuctionHouseData.getDefault();

    public List<AuctionHouseItem> getActiveItems() {
        return data.ACTIVE_LISTINGS;
    }

    public void tick(MinecraftServer server) {
        if(data == null) {
            return;
        }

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
                    AuctionHouseItem listedItem = interaction.getListing();
                    BigInteger value = listedItem.getValue().getAmount();
                    EconomyAccount account = CommonEconomy.getAccount(
                        player,
                        listedItem.getValue().getCurrencyIdentifier()
                    );
                    if(account == null) {
                        sendErrorMessage(player, false, "message.dandelion_auctions.no_account");
                        return;
                    }
                    EconomyTransaction transaction = account.decreaseBalance(value);
                    if( transaction.isFailure() ) {
                        sendErrorMessage(player, false, "message.dandelion_auctions.insufficient_funds");
                        return;
                    }

                    HistorySave.INSTANCE.getInstanceData().getData().addSale(
                        listedItem.getOwner(),
                        listedItem.getValue().getCurrencyIdentifier(),
                        listedItem.getValue().getAmount()
                    );
                    logPurchase(player, listedItem, server);
                    ItemStack resolution = popItem(interaction);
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
            ServerPlayer serverPlayer = PlayerHelper.getServerPlayer(item.getOwner(), server);
            if( item.getStack().isEmpty() ) {
                sendErrorMessage(serverPlayer, false, "message.dandelion_auctions.no_item");
                continue;
            }
            sendSound(serverPlayer, SoundEvents.VAULT_ACTIVATE);

            List<ServerPlayer> players = server.getPlayerList().getPlayers();
            players.remove(serverPlayer);
            sendAllInfoMessage(
                players,
                "message.dandelion_auctions.new_listing",
                Integer.toString( item.getStack().getCount() ),
                item.getStack().getItem().getDefaultInstance().getDisplayName().getString()
            );

            pushItem(item, server);
        }
        data.INACTIVE_LISTINGS.clear();

        //update all instances
        AuctionHouseMenu.updateAll();
    }

    private void delist(AuctionInteraction interaction) {
        ServerPlayer player = interaction.getActor();
        if(
            !player.getUUID().equals( interaction.getListing().getOwner() )
        ) {
            sendErrorMessage( interaction.getActor(), false, "message.dandelion_auctions.foreign_delist" );
            return;
        }

        ItemStack resolution = popItem(interaction, true);
        logDelisting(
            player,
            interaction.getListing(),
            resolution,
            player.level().getServer()
        );
        player.addItem(resolution);
    }

    private ItemStack popItem(final AuctionInteraction interaction) {
        return popItem(interaction, false);
    }
    private ItemStack popItem(final AuctionInteraction popInteraction, final boolean includeExpired) {
        ItemStack result = popItem(data.ACTIVE_LISTINGS, popInteraction);
        if(result != null) {
            return result;
        }

        if(includeExpired) {
            result = popItem(data.EXPIRED_LISTINGS, popInteraction);
        }
        if(result != null) {
            return result;
        }

        sendErrorMessage( popInteraction.getActor(), false, "message.dandelion_auctions.unknown_listing" );
        return ItemStack.EMPTY;
    }
    private @Nullable ItemStack popItem(
        final List<AuctionHouseItem> list,
        final AuctionInteraction interaction
    ) {
        AuctionHouseItem desiredItem = interaction.getListing();
        for(AuctionHouseItem item : list) {
            if( desiredItem.equals(item) ) {
                ItemStack copy = item.getStack().copy();
                list.remove(item);
                return copy;
            }
        }
        return null;
    }

    private boolean pushItem(
        final AuctionHouseItem item,
        final MinecraftServer server
    ) {
        UUID playerIdentifier = item.getOwner();
        ServerPlayer player = PlayerHelper.getServerPlayer(playerIdentifier, server);
        if(player == null) {
            DandelionAuctions.LOGGER.warn("Could not find player for listing of {}.", item);
            return false;
        }

        int owners_listings = AuctionHouseSave.getListingCountOf(playerIdentifier);
        int owners_limit    = PermissionHelper.getMaximumListingCount(playerIdentifier);
        if(owners_limit <= owners_listings) {
            sendErrorMessage(player, false, "message.dandelion_auctions.listing_limit");
            return false;
        }

        data.ACTIVE_LISTINGS.add(item);
        return true;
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
