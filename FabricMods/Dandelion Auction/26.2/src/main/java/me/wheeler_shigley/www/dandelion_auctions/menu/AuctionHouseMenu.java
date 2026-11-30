package me.wheeler_shigley.www.dandelion_auctions.menu;

import eu.pb4.sgui.api.gui.SimpleGui;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.LinkedList;
import java.util.List;

public class AuctionHouseMenu extends SimpleGui {
    public static final List<AuctionHouseMenu> INSTANCES = new LinkedList<>();
    private int PAGE_INDEX = 0;
    private List<ItemStack> items = new LinkedList<>();

    public AuctionHouseMenu(ServerPlayer player) {
        super(MenuType.GENERIC_9x6, player, false);
        INSTANCES.add(this);
    }

    public static void updateAll() {
        for(AuctionHouseMenu instance : INSTANCES) {
            instance.updatePageContents();
        }
    }
    private void updatePageContents() {
        items.clear();
        items.add( new ItemStack(Items.STICK) );
    }

    @Override
    public void onManualClose() {
        INSTANCES.remove(this);
    }
}
