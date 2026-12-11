package me.wheeler_shigley.www.dandelion_auctions.menu;

import eu.pb4.common.economy.api.CommonEconomy;
import eu.pb4.common.economy.api.EconomyCurrency;
import me.wheeler_shigley.www.dandelion_auctions.api.Translation;
import me.wheeler_shigley.www.dandelion_auctions.api.helper.PermissionHelper;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionHouseSave;
import me.wheeler_shigley.www.dandelion_auctions.history.HistorySave;
import me.wheeler_shigley.www.dandelion_auctions.history.PlayerHistory;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

import static me.wheeler_shigley.www.dandelion_auctions.DandelionAuctions.NAME_STYLE;
import static me.wheeler_shigley.www.dandelion_auctions.DandelionAuctions.PRICE_STYLE;

public class MenuDecorationItems {
    public static ItemStack history(
        @NotNull UUID playerIdentifier,
        @NotNull MinecraftServer server
    ) {
        PlayerHistory history = HistorySave.INSTANCE.getInstanceData().getData().get(playerIdentifier);
        if(history == null) {
            history = new PlayerHistory();
        }

        List<Translation> histories = new LinkedList<>();
        history.getHistory().forEach(
            (currencyIdentifier, saleHistory) -> {
                EconomyCurrency currency = CommonEconomy.getCurrency(server, currencyIdentifier);
                if(currency == null) {
                    return;
                }

                Component netProfitString = currency
                    .formatValueComponent(saleHistory.getNetProfit(), true)
                    .copy().withStyle(PRICE_STYLE)
                ;
                Component saleCount = Component
                    .literal( saleHistory.getSalesCount().toString() )
                    .withColor(TextColor.WHITE)
                ;
                histories.add(
                    new Translation(
                        "menu_item.dandelion_auctions.description.history",
                        netProfitString,
                        saleCount
                    )
                );
            }
        );
        if( histories.isEmpty() ) {
            histories.add(
                new Translation("menu_item.dandelion_auctions.empty_history")
            );
        }

        return new MenuItemBuilder(Items.WRITTEN_BOOK)
            .name( new Translation("menu_item.dandelion_auctions.sales_history") )
            .translationsLore(histories)
            .build()
        ;
    }

    public static ItemStack myListings(
        @NotNull UUID playerIdentifier
    ) {
        int playersOccupancy = AuctionHouseSave.getListingCountOf(playerIdentifier);

        List<Translation> lore = new LinkedList<>();
        String maximum = Integer.toString( PermissionHelper.getMaximumListingCount(playerIdentifier) );
        lore.add(
            new Translation(
                "menu_item.dandelion_auctions.listings.description.occupancy",
                Component.literal( Integer.toString(playersOccupancy) ).withStyle(NAME_STYLE),
                Component.literal(maximum).withStyle(NAME_STYLE)
            )
        );
        lore.add(
            new Translation("menu_item.dandelion_auctions.listings.description.view")
        );

        return new MenuItemBuilder(Items.CAULDRON)
            .name( new Translation("menu_item.dandelion_auctions.listings") )
            .translationsLore(lore)
            .build()
        ;
    }
}
