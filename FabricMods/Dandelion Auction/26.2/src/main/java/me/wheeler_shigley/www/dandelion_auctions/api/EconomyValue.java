package me.wheeler_shigley.www.dandelion_auctions.api;

import eu.pb4.common.economy.api.CommonEconomy;
import eu.pb4.common.economy.api.EconomyCurrency;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.NotNull;

import java.math.BigInteger;

public class EconomyValue {
    private final Identifier currencyIdentifier;
    private final BigInteger amount;

    public EconomyValue(
        @NotNull Identifier currencyIdentifier,
        @NotNull BigInteger value
    ) {
        this.currencyIdentifier = currencyIdentifier;
        this.amount = value;
    }
    public EconomyValue(
        @NotNull EconomyCurrency denomination,
        @NotNull BigInteger value
    ) {
        this.currencyIdentifier = denomination.id();
        this.amount = value;
    }

    public final EconomyCurrency getCurrency(MinecraftServer server) {
        return CommonEconomy.getCurrency(server, currencyIdentifier);
    }
    public final BigInteger getAmount() {
        return amount;
    }

    public String toString(MinecraftServer server) {
        return getCurrency(server).formatValue(amount, true);
    }
}
