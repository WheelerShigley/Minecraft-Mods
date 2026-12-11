package me.wheeler_shigley.www.dandelion_auctions.api;

import eu.pb4.common.economy.api.CommonEconomy;
import eu.pb4.common.economy.api.EconomyCurrency;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;

public class EconomyValue {
    private static final Identifier DEFAULT_CURRENCY_IDENTIFIER;

    private final Identifier currencyIdentifier;
    private final BigInteger amount;

    public EconomyValue(
        @NotNull BigInteger value
    ) {
        this.currencyIdentifier = DEFAULT_CURRENCY_IDENTIFIER;
        this.amount = value;
    }
    public EconomyValue(
        @Nullable Identifier currencyIdentifier,
        @NotNull BigInteger value
    ) {
        this.currencyIdentifier = (currencyIdentifier == null ? DEFAULT_CURRENCY_IDENTIFIER : currencyIdentifier);
        this.amount = value;
    }
    public EconomyValue(
        @NotNull EconomyCurrency denomination,
        @NotNull BigInteger value
    ) {
        this.currencyIdentifier = denomination.id();
        this.amount = value;
    }

    public final Identifier getCurrencyIdentifier() {
        return currencyIdentifier;
    }
    public final @Nullable EconomyCurrency getCurrency(MinecraftServer server) {
        return CommonEconomy.getCurrency(server, currencyIdentifier);
    }
    public final BigInteger getAmount() {
        return amount;
    }

    public String toString(final MinecraftServer server) {
        EconomyCurrency currency = getCurrency(server);
        if(currency == null) {
            return "null";
        }
        return currency.formatValue(amount, true);
    }

    static {
        DEFAULT_CURRENCY_IDENTIFIER = Identifier.fromNamespaceAndPath("fuji", "gold"); //TODO: configurable
    }
}
