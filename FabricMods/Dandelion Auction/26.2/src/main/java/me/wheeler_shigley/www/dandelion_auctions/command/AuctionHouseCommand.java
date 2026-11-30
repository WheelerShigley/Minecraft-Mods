package me.wheeler_shigley.www.dandelion_auctions.command;

import com.mojang.brigadier.Command;
import me.wheeler_shigley.www.dandelion_auctions.menu.AuctionHouseMenu;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

public class AuctionHouseCommand {
    private static final String[] ROOT = new String[] {"ah", "auctionhouse", "action_house"};
    private static final Command<CommandSourceStack> EXECUTE = (source) -> {
        ServerPlayer player = source.getSource().getPlayer();
        if(player == null) {
            return 1;
        }

        AuctionHouseMenu menu = new AuctionHouseMenu(player);
        menu.open();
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
                    .executes(EXECUTE)
            );
        };
    }

}
