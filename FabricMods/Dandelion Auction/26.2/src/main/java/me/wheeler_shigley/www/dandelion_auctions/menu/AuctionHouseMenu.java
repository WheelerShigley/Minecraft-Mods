package me.wheeler_shigley.www.dandelion_auctions.menu;

import eu.pb4.sgui.api.elements.GuiElement;
import eu.pb4.sgui.api.elements.GuiElementBuilder;
import me.wheeler_shigley.www.dandelion_auctions.api.Translation;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionHouseItem;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionHouseSave;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionInteraction;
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

public class AuctionHouseMenu extends PaginatedSimpleGui {
    private static final Style OCCUPANCY_STYLE;
    private static final Component TITLE;

    public static final List<AuctionHouseMenu> INSTANCES = new LinkedList<>();
    public MinecraftServer server = null;

    public AuctionHouseMenu(ServerPlayer player) {
        super(player, false);
        setTitle(TITLE);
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
            instance.setHeader();
            instance.setBody();
            instance.setFooter();
        }
    }

    public void setHeader() {
        ItemStack listingsStack; {
            int playersOccupancy = AuctionHouseSave.INSTANCE.getInstanceData().getListingsOf( player.getUUID() ).size();

            List<Translation> lore = new LinkedList<>();
            lore.add(
                new Translation(
                    "dandelion_actions.ah.occupancy",
                    Component.literal( Integer.toString(playersOccupancy) ).withStyle(OCCUPANCY_STYLE),
                    Component.literal( "10" ).withStyle(OCCUPANCY_STYLE) //TODO
                )
            );
            /* TODO
            lore.add(
                new Translation("dandelion_actions.ah.listings.view_description")
            );*/

            listingsStack = new MenuItemBuilder(Items.CAULDRON)
                .name( new Translation("dandelion_actions.ah.listings") )
                .lore(lore)
                .build()
            ;
        }

        setSlot(ROW_LENGTH-1, listingsStack);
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
                    AuctionHouseSave.INSTANCE.getInstanceData().getData().addInteraction(
                        new AuctionInteraction(player, item, AuctionInteraction.Type.POP)
                    );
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

    //TODO: fix
    @Override
    public void onManualClose() {
        INSTANCES.remove(this);
    }

    static {
        OCCUPANCY_STYLE = Style.EMPTY
            .withColor(TextColor.WHITE)
            .withItalic(false)
            .withBold(true)
        ;

        TITLE = Component.translatable("dandelion_auctions.ah.title");
    }
}
