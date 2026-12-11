package me.wheeler_shigley.www.dandelion_auctions.menu;

import eu.pb4.sgui.api.elements.GuiElement;
import eu.pb4.sgui.api.elements.GuiElementBuilder;
import me.wheeler_shigley.www.dandelion_auctions.api.Translation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public abstract class PaginatedSimpleGui extends DandelionAuctionMenu {
    private static final ItemStack PREVIOUS_ARROW, NEXT_ARROW;
    private GuiElement PREVIOUS, NEXT;

    int page_index = 0;

    public PaginatedSimpleGui(
        String translationKey,
        ServerPlayer player,
        boolean setsBody,
        DandelionAuctionMenu parent
    ) {
        super(translationKey, MenuType.GENERIC_9x6, player, parent);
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

    public void update() {
        setHeader();
        setBody();
        setFooter();
    }

    private void _setHeader() {
        for(int index = 0; index < WIDTH; index++) {
            this.setSlot(index, FILLER);
        }
        setHeader();
    }
    private void _setFooter() {
        for(int index = 5* WIDTH; index < 6* WIDTH; index++) {
            this.setSlot(index, FILLER);
        }
        setFooter();
    }

    public abstract void setHeader();
    public abstract void setBody();
    public void setFooter() {
        final int FOOTER_POSITION = 5* WIDTH;
        if(0 < page_index) {
            setSlot(
                FOOTER_POSITION,
                PREVIOUS
            );
        }
        if( page_index < getMaxPage()-1 ) {
            setSlot(
                FOOTER_POSITION + WIDTH - 1,
                NEXT
            );
        }
    }

    public abstract int getMaxPage();

    static {
        PREVIOUS_ARROW = ( new MenuItemBuilder(Items.ARROW) )
            .name( new Translation("menu_item.dandelion_auctions.previous_page") )
            .build()
        ;
        NEXT_ARROW = ( new MenuItemBuilder(Items.ARROW) )
            .name( new Translation("menu_item.dandelion_auctions.next_page") )
            .build()
        ;
    }
}
