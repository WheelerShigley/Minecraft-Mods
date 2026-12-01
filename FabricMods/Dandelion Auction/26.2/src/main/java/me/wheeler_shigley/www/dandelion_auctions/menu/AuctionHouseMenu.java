package me.wheeler_shigley.www.dandelion_auctions.menu;

import eu.pb4.sgui.api.elements.GuiElement;
import eu.pb4.sgui.api.elements.GuiElementBuilder;
import me.wheeler_shigley.www.dandelion_auctions.configuration.AuctionHouseItem;
import me.wheeler_shigley.www.dandelion_auctions.configuration.AuctionHouseSave;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedList;
import java.util.List;

public class AuctionHouseMenu extends PaginatedSimpleGui {
    public static final List<AuctionHouseMenu> INSTANCES = new LinkedList<>();

    public MinecraftServer server = null;

    public AuctionHouseMenu(ServerPlayer player) {
        super(player, false);
        INSTANCES.add(this);

        if(player == null) {
            this.server = null;
            return;
        }
        this.server = player.level().getServer();
        setBody();
    }

    public static void updateAll() {
        for(AuctionHouseMenu instance : INSTANCES) {
            instance.setBody();
        }
    }

    public void setBody() {
        int starting_index = this.page_index * BODY_LENGTH;
        int slot_index = ROW_LENGTH;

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
                (_, _, _, _) -> {
                    ItemStack result = AuctionHouseSave.DATA.popItem(item);
                    player.getInventory().add(result);
                }
            )
            .build()
        ;
    }

    @Override
    public void onManualClose() {
        INSTANCES.remove(this);
    }
}
