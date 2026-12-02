package me.wheeler_shigley.www.dandelion_auctions;

import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import me.wheeler_shigley.www.dandelion_auctions.command.AuctionHouseCommand;
import me.wheeler_shigley.www.dandelion_auctions.events.ServerLifeCycleListeners;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DandelionAuctions implements ModInitializer {
	public static final String MOD_ID = "dandelion_auctions";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/* TODO
	 * metadata item (top left)
	 * view personal listings menu
	 * Means of taking expired items and/or looking at all of one's listings (top right)
	 * arrows appear when they shouldn't (bug)
	 *
	 * Expiration-Duration Coloration (green/yellow/red)
	 * separator revision (lang)
	 * menu name
	 * race-condition testing (queue purchase-requests?, delay by 1tick)
	 *
	 * CommonEconomy: currency configuration
	 * Currency taking
	 * taking-error translations/messaging
	 * sounds
	 *
	 * LuckPerms: Expiry Length
	 * LuckPerms: Listings-Count
	 *
	 * Listing-Modes:
	 *     + sell
	 *     + auction
	 * 	   + buy (separate buy-order limits)
	 */
	//TODO: fix race-condition for purchases

	@Override
	public void onInitialize() {
		ServerLifeCycleListeners.register();
		AuctionHouseCommand.register();

		PolymerResourcePackUtils.addModAssets(MOD_ID);
		PolymerResourcePackUtils.markAsRequired();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
