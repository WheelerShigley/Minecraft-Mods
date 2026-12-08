package me.wheeler_shigley.www.dandelion_auctions.api.helper;

import java.time.Duration;
import java.util.UUID;

public class PermissionHelper {
    private static final int DEFAULT_MAXIMUM     = 3; //TODO: configurable
    private static final int DEFAULT_EXPIRY_DAYS = 7; //TODO: configurable

    public static int getMaximumListingCount(UUID playerIdentifier) {
        java.util.OptionalInt maximum = LuckPermsHelper.getMaximumPermission(
            playerIdentifier,
            "dandelion_auctions.listing_limit."
        );
        return maximum.isPresent() ? maximum.getAsInt() : DEFAULT_MAXIMUM;
    }

    public static Duration getExpiryDuration(UUID playerIdentifier) {
        java.util.OptionalInt maximum = LuckPermsHelper.getMaximumPermission(
            playerIdentifier,
            "dandelion_auctions.expiry_length."
        );
        int days = maximum.isPresent() ? maximum.getAsInt() : DEFAULT_EXPIRY_DAYS;
        return Duration.ofDays(days);
    }
}
