package me.wheeler_shigley.www.dandelion_auctions.menu;

import eu.pb4.sgui.api.elements.GuiElement;
import eu.pb4.sgui.api.elements.GuiElementBuilder;
import me.wheeler_shigley.www.dandelion_auctions.api.Translation;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionHouseItem;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionHouseSave;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionInteraction;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ConfirmationMenu extends DandelionAuctionMenu {
    private GuiElement REJECTION_ELEMENT, CONFIRMATION_ELEMENT;

    private final AuctionHouseItem auctionHouseItem;

    public ConfirmationMenu(
        ServerPlayer player,
        AuctionHouseItem item,
        DandelionAuctionMenu parent
    ) {
        super(
            "menu.dandelion_auctions.confirmation.title",
            MenuType.GENERIC_9x3,
            player,
            parent
        );

        initialize();
        auctionHouseItem = item;
        update();
    }

    private void initialize() {
        /*Rejection Element*/ {
            final ItemStack REJECTION_STACK = new MenuItemBuilder( Items.STAINED_GLASS_PANE.red() )
                .name(
                    new Translation("menu_item.dandelion_auctions.confirmation.reject"),
                    Style.EMPTY.withColor(TextColor.RED).withItalic(false)
                )
                .build()
            ;
            REJECTION_ELEMENT = GuiElementBuilder
                .from(REJECTION_STACK)
                .setCallback(
                    (_, _, _, _) -> {
                        this.close();
                    }
                )
                .build()
            ;
        }

        /*Confirmation Element*/ {
            final ItemStack CONFIRMATION_STACK = new MenuItemBuilder( Items.STAINED_GLASS_PANE.green() )
                .name(
                    new Translation("menu_item.dandelion_auctions.confirmation.confirm"),
                    Style.EMPTY.withColor(TextColor.GREEN).withItalic(false)
                )
                .build()
            ;
            CONFIRMATION_ELEMENT = GuiElementBuilder
                .from(CONFIRMATION_STACK)
                .setCallback(
                    (_, _, _, _) -> {
                        AuctionHouseSave.INSTANCE.getInstanceData().getData().addInteraction(
                            new AuctionInteraction(player, auctionHouseItem, AuctionInteraction.Type.PURCHASE)
                        );
                        this.close();
                    }
                )
                .build()
            ;
        }
    }

    private void setRejection() {
        for(int y = 0; y < getHeight(); y++) {
            for(int x = 0; x < WIDTH/3; x++) {
                final int position = x + y*WIDTH;
                setSlot(position, REJECTION_ELEMENT);
            }
        }
    }
    private void setConfirmation() {
        for(int y = 0; y < getHeight(); y++) {
            for(int x = WIDTH; WIDTH * 2/3 < x; x--) {
                final int position = x + y*WIDTH - 1;
                setSlot(position, CONFIRMATION_ELEMENT);
            }
        }

    }

    private void setItem() {
        int position = getHeight()*WIDTH / 2;
        setSlot(
            position,
            auctionHouseItem.toSanitizedItemStack( player.level().getServer() )
        );
    }

    @Override
    public void update() {
        //TODO: check for availability on each tick, fallback when false?
        fill();
        setRejection();
        setItem();
        setConfirmation();
    }
}
