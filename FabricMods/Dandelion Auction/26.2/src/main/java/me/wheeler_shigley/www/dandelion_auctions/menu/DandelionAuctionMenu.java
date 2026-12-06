package me.wheeler_shigley.www.dandelion_auctions.menu;

import eu.pb4.sgui.api.elements.GuiElement;
import eu.pb4.sgui.api.elements.GuiElementBuilder;
import eu.pb4.sgui.api.gui.SimpleGui;
import eu.pb4.sgui.api.gui.SlotBasedGui;
import me.wheeler_shigley.www.dandelion_auctions.api.Translation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.LinkedList;
import java.util.List;

public abstract class DandelionAuctionMenu extends SimpleGui {
    private static final List<DandelionAuctionMenu> INSTANCES = new LinkedList<>();

    public static final int HEIGHT = 6;
    public static final int WIDTH = 9;
    public static final int BODY_LENGTH = 4*WIDTH;
    public static final GuiElement FILLER;

    final SlotBasedGui PARENT;

    public DandelionAuctionMenu(
        String translationKey,
        ServerPlayer player,
        DandelionAuctionMenu parent
    ) {
        this.PARENT = parent;
        //TODO: allow different sizes
        super(MenuType.GENERIC_9x6, player, false);

        this.setTitle(
            ( new Translation(translationKey) ).toComponent()
        );

        INSTANCES.add(this);
    }

    public abstract void update();
    public static void updateAll() {
        INSTANCES.forEach(DandelionAuctionMenu::update);
    }

    @Override
    public void onManualClose() {
        INSTANCES.remove(this);
        if(PARENT != null) {
            PARENT.open();
        }
    }

    public void fill() {
        for(int index = 0; index < 6* WIDTH; index++) {
            setSlot(index, FILLER);
        }
    }

    static {
        ItemStack _filler = new ItemStack( Items.STAINED_GLASS_PANE.lightGray() );
        _filler.set(
                DataComponents.CUSTOM_NAME,
                Component.literal(" ")
        );
        FILLER = GuiElementBuilder.from(_filler).build();
    }
}
