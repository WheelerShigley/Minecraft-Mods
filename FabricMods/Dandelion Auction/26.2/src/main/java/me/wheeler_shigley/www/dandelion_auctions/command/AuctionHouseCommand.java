package me.wheeler_shigley.www.dandelion_auctions.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionHouseData;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionHouseSave;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionInteraction;
import me.wheeler_shigley.www.dandelion_auctions.menu.AuctionHouseMenu;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class AuctionHouseCommand {
    private static final String[] ROOT = new String[] {"ah", "auctionhouse", "action_house"};
    private static final Command<CommandSourceStack> OPEN = (source) -> {
        ServerPlayer player = source.getSource().getPlayer();
        if(player == null) {
            return 1;
        }

        AuctionHouseMenu menu = new AuctionHouseMenu(player);
        menu.open();
        return 0;
    };
    private static final Command<CommandSourceStack> SELL = (source) -> {
        ServerPlayer player = source.getSource().getPlayer();
        if(player == null) {
            return 1;
        }
        ItemStack stack = player.getActiveItem();

        AuctionInteraction interaction = new AuctionInteraction( player, stack.copy() );
        AuctionHouseData data = AuctionHouseSave.INSTANCE.getInstanceData().getData();

        //TODO: pricing
        Double price = DoubleArgumentType.getDouble(source, "price");

        ItemStack takenItem = ItemStack.EMPTY;
        if( data.wouldAccept(interaction) ) {
            //take item from player
            takenItem = stack.split( stack.count() );
        }
        if( stack.isEmpty() && !takenItem.isEmpty() ) {
            //once the correct item is verified, then add its interaction
            data.addInteraction(interaction, false);
            //TODO: message player (success)
        }
        //TODO: message player (failure)
        return 0;
    };

    public static void register() {
        for(String _root : ROOT) {
            register(_root);
        }
    }
    private static void register(final String root) {
        CommandRegistrationCallback.EVENT.register( getListener(root) );
    }
    private static CommandRegistrationCallback getListener(final String root) {
        return (dispatcher, _, _) -> {
            dispatcher.register(
                Commands
                    .literal(root)
                    .executes(OPEN)
                    .then(
                        Commands
                            .literal("sell")
                            .then(
                                Commands
                                    .argument( "price", DoubleArgumentType.doubleArg() )
                                    .executes(SELL)
                            )
                    )
            );
        };
    }

}
