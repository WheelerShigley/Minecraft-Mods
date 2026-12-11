package me.wheeler_shigley.www.dandelion_auctions.menu;

import eu.pb4.sgui.api.ClickType;
import eu.pb4.sgui.api.elements.GuiElement;
import eu.pb4.sgui.api.elements.GuiElementBuilder;
import me.wheeler_shigley.www.dandelion_auctions.api.Translation;
import me.wheeler_shigley.www.dandelion_auctions.api.helper.PermissionHelper;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionHouseItem;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionHouseSave;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionInteraction;
import me.wheeler_shigley.www.dandelion_auctions.history.HistorySave;
import me.wheeler_shigley.www.dandelion_auctions.history.PlayerHistory;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedList;
import java.util.List;

import static me.wheeler_shigley.www.dandelion_auctions.menu.MenuItems.getHistoryMenuItem;

public class AuctionHouseMenu extends PaginatedSimpleGui {
    private static final Style OCCUPANCY_STYLE;

    public MinecraftServer server;

    public AuctionHouseMenu(ServerPlayer player) {
        super(
            "menu.dandelion_auctions.auction_house.title",
            player,
            false,
            null
        );

        if(player == null) {
            this.server = null;
            return;
        }
        this.server = player.level().getServer();
        setBody();
    }

    public void setHeader() {
        setSlot(
            0,
            getHistoryMenuItem( player.getUUID(), player.level().getServer() )
        );

        //TODO: abstract to MenuItems.java
        ItemStack listingsStack; {
            int playersOccupancy = AuctionHouseSave.getListingCountOf( player.getUUID() );

            List<Translation> lore = new LinkedList<>();
            String maximum = Integer.toString(  PermissionHelper.getMaximumListingCount( player.getUUID() )  );
            lore.add(
                new Translation(
                    "menu_item.dandelion_auctions.listings.description.occupancy",
                    Component.literal( Integer.toString(playersOccupancy) ).withStyle(OCCUPANCY_STYLE),
                    Component.literal(maximum).withStyle(OCCUPANCY_STYLE)
                )
            );
            lore.add(
                new Translation("menu_item.dandelion_auctions.listings.description.view")
            );

            listingsStack = new MenuItemBuilder(Items.CAULDRON)
                .name( new Translation("menu_item.dandelion_auctions.listings") )
                .translationsLore(lore)
                .build()
            ;
        }
        GuiElement.ClickCallback listingsCallback = (_, _, _, _) -> {
            OwnedListingsMenu menu = new OwnedListingsMenu(player, true, this);
            menu.open();
        };
        setSlot(WIDTH -1, listingsStack, listingsCallback);
    }

    public void setBody() {
        int starting_index = this.page_index * BODY_LENGTH;
        int slot_index = WIDTH;


        List<AuctionHouseItem> items = AuctionHouseSave.DATA.getActiveItems();
        for(int index = starting_index; index < starting_index + BODY_LENGTH; index++) {
            AuctionHouseItem item = null;
            if( index < items.size() ) {
                item = items.get(index);
            }

            setSlot( slot_index++, getElement(item) );
        }
    }
    private GuiElement getElement(@Nullable AuctionHouseItem item) {
        if(item == null) {
            return FILLER;
        }

        ItemStack sanitizedStack = item.toSanitizedItemStack(server);
        return GuiElementBuilder
            .from(sanitizedStack)
            .setCallback(
                (_, clickType, _, _) -> {
                    boolean bypassConfirmation = (
                        clickType.equals(ClickType.MOUSE_LEFT_SHIFT)
                        || item.getOwner().equals( player.getUUID() )
                    );
                    if(bypassConfirmation) {
                        AuctionHouseSave.INSTANCE.getInstanceData().getData().addInteraction(
                            new AuctionInteraction(player, item, AuctionInteraction.Type.PURCHASE)
                        );
                    } else {
                        ConfirmationMenu confirmationMenu = new ConfirmationMenu(player, item, this);
                        confirmationMenu.open();
                    }
                }
            )
            .build()
        ;
    }

    public int getMaxPage() {
        return (int)Math.ceil(
            ( (double)AuctionHouseSave.INSTANCE.getInstanceData().getActiveItems().size() )
            / ( (double)BODY_LENGTH )
        );
    }

    static {
        OCCUPANCY_STYLE = Style.EMPTY
            .withColor(TextColor.WHITE)
            .withItalic(false)
            .withBold(true)
        ;
    }
}
