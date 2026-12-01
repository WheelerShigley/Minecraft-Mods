package me.wheeler_shigley.www.dandelion_auctions.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import me.wheeler_shigley.www.dandelion_auctions.configuration.AuctionHouseSave;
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
        //TODO: pricing
        Double price = DoubleArgumentType.getDouble(source, "price");

        boolean wasAccepted = AuctionHouseSave.INSTANCE.getInstanceData().pushItem(
            player.getUUID(),
            stack
        );
        if(wasAccepted) {
            player.getInventory().removeItem(stack);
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
