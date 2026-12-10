package me.wheeler_shigley.www.dandelion_auctions;

import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import me.wheeler_shigley.www.dandelion_auctions.command.AuctionHouseCommand;
import me.wheeler_shigley.www.dandelion_auctions.compatibilities.*;
import me.wheeler_shigley.www.dandelion_auctions.events.ServerLifeCycleListeners;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DandelionAuctions implements ModInitializer {
	public static final String MOD_ID;
	public static final Logger LOGGER;

	public static final Compatibility LUCK_PERMS_COMPATIBILITY;
	public static final Compatibility COMMON_ECONOMY_API_COMPATIBILITY;

	/* TODO
	 ** metadata tracking (history)
	 ** [personal] sales-history item (top left)
	 *
	 * info-logging listing interaction resolutions (LOGGER.info)
	 * sounds (?)
	 *
	 * Sorting by
	 *     + recency (listing date)
	 *     + price high-to-low
	 *     + price low-to-high
	 *     + expiry time (soonest)
	 *     + expiry time (farthest)
	 * save sort-by configuration in new codec with Savable< Map<Player, PlayerPreferences> >
	 *
	 * Listing-Modes:
	 *     + sell
	 *     + auction
	 *     + order
	 * mode-colorations (name-color + lore-message):
	 *    + buy-it-now:  blue   (2)
	 *    + auction-bid: yellow (e)
	 *    + contribute:  green  (a)
	 *
	 * Filters
	 *    + Categories (pre-defined, with tags?)
	 *    + String (regex) search
	 *    + price-range
	 *    + owner
	 *    + date-range
	 *
	 * Offline-sales tracking
	 * Offline-sales notification, on log-in
	 */

	@Override
	public void onInitialize() {
		ServerLifeCycleListeners.register();
		AuctionHouseCommand.register();

		PolymerResourcePackUtils.addModAssets(MOD_ID);
		PolymerResourcePackUtils.markAsRequired();
	}

	static {
		MOD_ID = "dandelion_auctions";
		LOGGER = LoggerFactory.getLogger(MOD_ID);

		LUCK_PERMS_COMPATIBILITY = new LuckPermsCompatibility();
		COMMON_ECONOMY_API_COMPATIBILITY = new CommonEconomyCompatibility();
	}
}
