package me.wheeler_shigley.www.dandelion_auctions.configuration;

import com.google.common.reflect.TypeToken;
import eu.pb4.common.economy.api.CommonEconomy;
import me.wheeler_shigley.www.dandelion_auctions.api.configuration.Codec;
import net.minecraft.resources.Identifier;

import java.lang.reflect.Type;

public class ConfigurationSave implements Codec<Configuration, ConfigurationData> {
    public static final ConfigurationSave INSTANCE = new ConfigurationSave();
    public static Configuration DATA = INSTANCE.load(null);

    @Override
    public Configuration getDefaultCodec() {
        Configuration configuration = new Configuration();
        configuration.setData(
            new ConfigurationData(
                7,
                3,
                Identifier.fromNamespaceAndPath("namespace", "path"),
                true
            )
        );
        return configuration;
    }

    @Override
    public Configuration getEmptyData() {
        return getDefaultCodec();
    }

    @Override
    public Configuration getInstanceData() {
        return DATA;
    }

    @Override
    public Type getDataType() {
        return new TypeToken<ConfigurationData>() {}.getType();
    }

    @Override
    public String getConfigName() {
        return "configuration.json";
    }
}
