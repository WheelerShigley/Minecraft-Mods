package me.wheeler_shigley.www.dandelion_auctions.menu;

import eu.pb4.sgui.api.ClickType;
import eu.pb4.sgui.api.elements.GuiElement;
import eu.pb4.sgui.api.elements.GuiElementBuilder;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionHouseItem;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionHouseSave;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionInteraction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

import static me.wheeler_shigley.www.dandelion_auctions.menu.MenuDecorationItems.history;
import static me.wheeler_shigley.www.dandelion_auctions.menu.MenuDecorationItems.myListings;

public class AuctionHouseMenu extends PaginatedSimpleGui {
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
        UUID playerIdentifier = player.getUUID();

        setSlot(
            0,
            history( playerIdentifier, player.level().getServer() )
        );

        GuiElement.ClickCallback listingsCallback = (_, _, _, _) -> {
            OwnedListingsMenu menu = new OwnedListingsMenu(player, true, this);
            menu.open();
        };
        setSlot(WIDTH -1, myListings(playerIdentifier), listingsCallback);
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

            GuiElement element = getElement(item);
            setSlot(
                slot_index++,
                (element != null ? element : FILLER)
            );
        }
    }
    private GuiElement getElement(@Nullable AuctionHouseItem item) {
        if(item == null) {
            return null;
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
}
