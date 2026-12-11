package me.wheeler_shigley.www.dandelion_auctions.history;

import com.google.common.reflect.TypeToken;
import me.wheeler_shigley.www.dandelion_auctions.api.configuration.Codec;

import java.lang.reflect.Type;

public class HistorySave implements Codec<History, PlayersHistory> {
    public static final HistorySave INSTANCE = new HistorySave();
    public static History DATA = INSTANCE.load(null);

    @Override
    public History getDefaultCodec() {
        History defaultCodec = new History();
        defaultCodec.setData(
            PlayersHistory.getDefault()
        );
        return defaultCodec;
    }

    @Override
    public History getEmptyData() {
        return new History();
    }

    @Override
    public History getInstanceData() {
        return DATA;
    }

    @Override
    public Type getDataType() {
        return new TypeToken<PlayersHistory>() {}.getType();
    }

    @Override
    public String getConfigName() {
        return "history.json";
    }
}
