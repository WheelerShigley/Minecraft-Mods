package me.wheeler_shigley.www.dandelion_auctions.menu;

import eu.pb4.sgui.api.elements.GuiElement;
import eu.pb4.sgui.api.gui.SlotBasedGui;
import me.wheeler_shigley.www.dandelion_auctions.api.Translation;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionHouseItem;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionHouseSave;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionInteraction;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public class OwnedListingsMenu extends PaginatedSimpleGui {
    public OwnedListingsMenu(ServerPlayer player, boolean setsBody, SlotBasedGui parent) {
        super(player, setsBody, parent);

        this.setTitle(
            Component.translatable("dandelion_auctions.own.title")
        );
    }

    @Override
    public void setHeader() {
        ItemStack backStack = new MenuItemBuilder(Items.ARROW)
            .name(
                new Translation("dandelion_auctions.own.back")
            )
            .build()
        ;
        GuiElement.ClickCallback backCallback = (_, _, _, _) -> {
            if(PARENT != null) {
                PARENT.open();
            } else {
                this.close();
            }
        };

        if(PARENT != null) {
            setSlot(0, backStack, backCallback);
        }
    }

    @Override
    public void setBody() {
        //empty
        for(int index = ROW_LENGTH; index < BODY_LENGTH; index++) {
            setSlot(index, FILLER);
        }

        List<AuctionHouseItem> items = AuctionHouseSave.INSTANCE.getInstanceData().getListingsOf( player.getUUID() );
        int index = ROW_LENGTH;
        for(AuctionHouseItem item : items) {
            GuiElement.ClickCallback itemCallback = (_, _, _, _) -> {
                AuctionHouseSave.INSTANCE.getInstanceData().getData().addInteraction(
                    new AuctionInteraction(player, item, AuctionInteraction.Type.DELIST)
                );
                player.sendSystemMessage(
                    Component.translatable("dandelion_auctions.own.removed").withStyle(ChatFormatting.YELLOW)
                );
            };
            setSlot(
                index++,
                item.toSanitizedItemStack( player.level().getServer() ),
                itemCallback
            );
        }
    }

    @Override
    public int getMaxPage() {
        return (int)Math.ceil(
            ( (double)AuctionHouseSave.getListingCountOf( player.getUUID() ) )
            / ( (double)BODY_LENGTH )
        );
    }
}
