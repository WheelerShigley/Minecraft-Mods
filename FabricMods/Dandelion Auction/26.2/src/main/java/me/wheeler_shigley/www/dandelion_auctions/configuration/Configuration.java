package me.wheeler_shigley.www.dandelion_auctions.configuration;

import me.wheeler_shigley.www.dandelion_auctions.api.configuration.Savable;

public class Configuration implements Savable<ConfigurationData> {
    private ConfigurationData data = ConfigurationData.getDefault();

    @Override
    public ConfigurationData getData() {
        return data;
    }

    @Override
    public void setData(ConfigurationData data) {
        this.data = data;
    }
}
