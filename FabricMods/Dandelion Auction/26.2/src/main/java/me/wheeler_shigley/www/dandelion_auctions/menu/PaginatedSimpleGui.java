package me.wheeler_shigley.www.dandelion_auctions.menu;

import eu.pb4.sgui.api.elements.GuiElement;
import eu.pb4.sgui.api.elements.GuiElementBuilder;
import eu.pb4.sgui.api.gui.SimpleGui;
import me.wheeler_shigley.www.dandelion_auctions.DandelionAuctions;
import me.wheeler_shigley.www.dandelion_auctions.api.Translation;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public abstract class PaginatedSimpleGui extends SimpleGui {
    public static final int ROW_LENGTH = 9;
    public static final int BODY_LENGTH = 4*ROW_LENGTH;
    public static final GuiElement FILLER;

    private static final ItemStack PREVIOUS_ARROW, NEXT_ARROW;
    private GuiElement PREVIOUS, NEXT;

    int page_index = 0;

    public PaginatedSimpleGui(ServerPlayer player, boolean setsBody) {
        super(MenuType.GENERIC_9x6, player, false);
        initialize();

        _setHeader();
        if(setsBody) {
            setBody();
        }
        _setFooter();
    }

    private void initialize() {
        PREVIOUS = GuiElementBuilder
            .from(PREVIOUS_ARROW)
            .setCallback(
                (_, _, _, _) -> {
                    page_index = Math.max(0, page_index-1);
                    setBody();
                    setFooter();
                }
            )
            .build()
        ;
        NEXT = GuiElementBuilder
            .from(NEXT_ARROW)
            .setCallback(
                (_, _, _, _) -> {
                    page_index = Math.max(getMaxPage(), page_index+1);
                    setBody();
                    setFooter();
                }
            )
            .build()
        ;
    }

    private void _setHeader() {
        for(int index = 0; index < ROW_LENGTH; index++) {
            this.setSlot(index, FILLER);
        }
        setHeader();
    }
    private void _setFooter() {
        for(int index = 5*ROW_LENGTH; index < 6*ROW_LENGTH; index++) {
            this.setSlot(index, FILLER);
        }
        setFooter();
    }

    public abstract void setHeader();
    public abstract void setBody();
    public void setFooter() {
        final int FOOTER_POSITION = 5*ROW_LENGTH;
        int page_count = AuctionHouseMenu.INSTANCES.size()-1;
        if(0 < page_index) {
            setSlot(
                FOOTER_POSITION,
                PREVIOUS
            );
        }
        if(page_index < page_count) {
            setSlot(
                FOOTER_POSITION + ROW_LENGTH - 1,
                NEXT
            );
        }
    }

    public abstract int getMaxPage();

    static {
        ItemStack _filler = new ItemStack( Items.STAINED_GLASS_PANE.lightGray() );
        _filler.set(
            DataComponents.CUSTOM_NAME,
            Component.literal(" ")
        );
        FILLER = GuiElementBuilder.from(_filler).build();

        PREVIOUS_ARROW = ( new MenuItemBuilder(Items.ARROW) )
            .name( new Translation("dandelion_auctions.menu.previous") )
            .build()
        ;
        NEXT_ARROW = ( new MenuItemBuilder(Items.ARROW) )
            .name( new Translation("dandelion_auctions.menu.next") )
            .build()
        ;
    }
}
