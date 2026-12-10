package me.wheeler_shigley.www.dandelion_auctions.history;

import net.minecraft.resources.Identifier;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

public class PlayerHistory {
    Map<Identifier, CurrencySaleHistory> history = new HashMap<>();

    public void addSale(Identifier currencyIdentifier, BigInteger value) {
        CurrencySaleHistory currencySaleHistory = history.getOrDefault(
            currencyIdentifier,
            new CurrencySaleHistory()
        );
        currencySaleHistory.addSale(value);
        history.put(currencyIdentifier, currencySaleHistory);
    }
}
