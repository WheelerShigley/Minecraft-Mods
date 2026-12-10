package me.wheeler_shigley.www.dandelion_auctions.configuration;

import net.minecraft.resources.Identifier;

public record ConfigurationData(
    int DEFAULT_EXPIRY_DAYS,
    int DEFAULT_LISTING_LIMIT,
    Identifier DEFAULT_CURRENCY
) {}
