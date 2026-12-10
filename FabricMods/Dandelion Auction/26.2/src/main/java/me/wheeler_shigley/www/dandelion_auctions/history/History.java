package me.wheeler_shigley.www.dandelion_auctions.history;

import me.wheeler_shigley.www.dandelion_auctions.api.configuration.Savable;

public class History implements Savable<PlayersHistory> {
    PlayersHistory data = new PlayersHistory();

    @Override
    public PlayersHistory getData() {
        return data;
    }

    @Override
    public void setData(PlayersHistory data) {
        this.data = data;
    }
}
