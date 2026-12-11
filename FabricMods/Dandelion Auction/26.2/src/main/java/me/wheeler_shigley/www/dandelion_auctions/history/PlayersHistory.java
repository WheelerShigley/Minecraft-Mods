package me.wheeler_shigley.www.dandelion_auctions.history;

import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayersHistory {
    private final Map<UUID, PlayerHistory> playersHistory = new HashMap<>();

    public static PlayersHistory getDefault() {
        return new PlayersHistory();
    }

    public @Nullable PlayerHistory get(UUID identifier) {
        return this.playersHistory.get(identifier);
    }

    public void addSale(UUID playerIdentifier, Identifier currencyIdentifier, BigInteger value) {
        PlayerHistory playerHistory = get(playerIdentifier);
        if(playerHistory == null) {
            playerHistory = new PlayerHistory();
            this.playersHistory.put(playerIdentifier, playerHistory);
        }
        playerHistory.addSale(currencyIdentifier, value);
    }
}
