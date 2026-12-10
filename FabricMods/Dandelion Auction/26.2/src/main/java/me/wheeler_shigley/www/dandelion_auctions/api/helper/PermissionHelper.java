package me.wheeler_shigley.www.dandelion_auctions.api.helper;

import me.wheeler_shigley.www.dandelion_auctions.configuration.ConfigurationSave;

import java.time.Duration;
import java.util.UUID;

public class PermissionHelper {
    public static int getMaximumListingCount(UUID playerIdentifier) {
        java.util.OptionalInt maximum = LuckPermsHelper.getMaximumPermission(
            playerIdentifier,
            "dandelion_auctions.listing_limit."
        );
        return maximum.isPresent() ? maximum.getAsInt() : ConfigurationSave.INSTANCE.getInstanceData().getData().DEFAULT_LISTING_LIMIT();
    }

    public static Duration getExpiryDuration(UUID playerIdentifier) {
        java.util.OptionalInt maximum = LuckPermsHelper.getMaximumPermission(
            playerIdentifier,
            "dandelion_auctions.expiry_length."
        );
        int days = maximum.isPresent() ? maximum.getAsInt() : ConfigurationSave.INSTANCE.getInstanceData().getData().DEFAULT_EXPIRY_DAYS();
        return Duration.ofDays(days);
    }
}
