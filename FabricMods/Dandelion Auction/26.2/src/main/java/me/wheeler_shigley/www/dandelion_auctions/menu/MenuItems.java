package me.wheeler_shigley.www.dandelion_auctions.menu;

import eu.pb4.common.economy.api.CommonEconomy;
import eu.pb4.common.economy.api.EconomyCurrency;
import me.wheeler_shigley.www.dandelion_auctions.api.Translation;
import me.wheeler_shigley.www.dandelion_auctions.history.HistorySave;
import me.wheeler_shigley.www.dandelion_auctions.history.PlayerHistory;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

public class MenuItems {
    private static final Style PRICE_STYLE;

    public static ItemStack getHistoryMenuItem(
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

    static {
        PRICE_STYLE = Style.EMPTY.withColor(TextColor.GOLD).withItalic(false);
    }
}
