package me.wheeler_shigley.www.dandelion_auctions.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import eu.pb4.common.economy.api.CommonEconomy;
import eu.pb4.common.economy.api.EconomyCurrency;
import me.wheeler_shigley.www.dandelion_auctions.api.EconomyValue;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionHouseData;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionHouseSave;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionInteraction;
import me.wheeler_shigley.www.dandelion_auctions.configuration.ConfigurationSave;
import me.wheeler_shigley.www.dandelion_auctions.menu.AuctionHouseMenu;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;

import static me.wheeler_shigley.www.dandelion_auctions.api.MessageHelper.sendErrorMessage;
import static me.wheeler_shigley.www.dandelion_auctions.api.MessageHelper.sendSuccessMessage;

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
    private static final Command<CommandSourceStack> SELL_UNIDENTIFIED = (source) -> {
        ServerPlayer player = source.getSource().getPlayer();
        if(player == null) {
            return 1;
        }

        return sell(
            player,
            null,
            DoubleArgumentType.getDouble(source, "price")
        );
    };
    private static final Command<CommandSourceStack> SELL_IDENTIFIED = (source) -> {
        ServerPlayer player = source.getSource().getPlayer();
        if(player == null) {
            return 1;
        }

        return sell(
            player,
            IdentifierArgument.getId(source, "currency"),
            DoubleArgumentType.getDouble(source, "price")
        );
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
                                    .executes(SELL_UNIDENTIFIED)
                                    .then(
                                        Commands
                                            .argument("currency", IdentifierArgument.id() )
                                            .suggests(
                                                new CurrencyIdentifierSuggester()
                                            )
                                            .executes(SELL_IDENTIFIED)
                                    )
                            )
                    )
            );
        };
    }

    private static int sell(
        final @NotNull  ServerPlayer serverPlayer,
        final @Nullable Identifier currencyIdentifier,
        final           double price
    ) {
        if(price <= 0.0) {
            sendErrorMessage(serverPlayer, "dandelion_auctions.non_positive_price");
            return 1;
        }

        EconomyCurrency currency; {
            Identifier _currencyIdentifier;
            if(currencyIdentifier == null) {
                _currencyIdentifier = ConfigurationSave.INSTANCE.getInstanceData().getData().DEFAULT_CURRENCY();
            } else {
                _currencyIdentifier = currencyIdentifier;
            }

            currency = CommonEconomy.getCurrency(
                serverPlayer.level().getServer(),
                _currencyIdentifier
            );
        }

        EconomyValue value; {
            BigInteger _price = BigInteger.valueOf(
                (long)(100.0*price)
            );
            if(currency != null) {
                value = new EconomyValue(currency, _price);
            } else {
                value = new EconomyValue(_price);
            }
        }

        AuctionHouseData data = AuctionHouseSave.INSTANCE.getInstanceData().getData();

        ItemStack itemStack = serverPlayer.getActiveItem();
        AuctionInteraction interaction = new AuctionInteraction( serverPlayer, itemStack.copy(), value );

        ItemStack takenItem = ItemStack.EMPTY;
        if( data.wouldAccept(interaction) ) {
            //take item from player
            takenItem = itemStack.split( itemStack.count() );
        }
        if( itemStack.isEmpty() && !takenItem.isEmpty() ) {
            //once the correct item is verified, then add its interaction
            data.addInteraction(interaction, false);
            sendSuccessMessage(serverPlayer, "message.dandelion_auctions.listing_success");
            return 0;
        }
        sendErrorMessage(serverPlayer, "message.dandelion_auctions.listing_failure");
        return 1;
    }
}
