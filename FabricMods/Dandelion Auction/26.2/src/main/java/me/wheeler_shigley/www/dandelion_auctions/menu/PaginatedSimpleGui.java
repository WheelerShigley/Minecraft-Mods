package me.wheeler_shigley.www.dandelion_auctions.menu;

import eu.pb4.sgui.api.elements.GuiElement;
import eu.pb4.sgui.api.elements.GuiElementBuilder;
import eu.pb4.sgui.api.gui.SimpleGui;
import eu.pb4.sgui.api.gui.SlotBasedGui;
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

import java.util.LinkedList;
import java.util.List;

public abstract class PaginatedSimpleGui extends SimpleGui {
    public static final int ROW_LENGTH = 9;
    public static final int BODY_LENGTH = 4*ROW_LENGTH;
    public static final GuiElement FILLER;

    private static final List<PaginatedSimpleGui> INSTANCES = new LinkedList<>();
    private static final ItemStack PREVIOUS_ARROW, NEXT_ARROW;
    private GuiElement PREVIOUS, NEXT;
    final SlotBasedGui PARENT;

    int page_index = 0;

    public PaginatedSimpleGui(ServerPlayer player, boolean setsBody, SlotBasedGui parent) {
        super(MenuType.GENERIC_9x6, player, false);
        this.PARENT = parent;
        initialize();
        INSTANCES.add(this);

        _setHeader();
        if(setsBody) {
            setBody();
        }
        _setFooter();
    }

    @Override
    public void onManualClose() {
        INSTANCES.remove(this);
        if(PARENT != null) {
            PARENT.open();
        }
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

    public static void updateAll() {
        for(PaginatedSimpleGui instance : INSTANCES) {
            instance.setHeader();
            instance.setBody();
            instance.setFooter();
        }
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
        if(0 < page_index) {
            setSlot(
                FOOTER_POSITION,
                PREVIOUS
            );
        }
        if( page_index < getMaxPage()-1 ) {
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
