package me.wheeler_shigley.www.dandelion_auctions.configuration;

import net.minecraft.resources.Identifier;

public record ConfigurationData(
    int DEFAULT_EXPIRY_DAYS,
    int DEFAULT_LISTING_LIMIT,
    Identifier DEFAULT_CURRENCY,
    boolean LOGGING_ENABLED,
    NotificationType LISTING_NOTIFICATIONS
) {
    public static ConfigurationData getDefault() {
        return new ConfigurationData(
            7,
            3,
            Identifier.fromNamespaceAndPath("namespace", "path"),
            true,
            NotificationType.ActionBar
        );
    }
}
