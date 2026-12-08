package me.wheeler_shigley.www.dandelion_auctions;

import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import me.wheeler_shigley.www.dandelion_auctions.command.AuctionHouseCommand;
import me.wheeler_shigley.www.dandelion_auctions.compatibilities.*;
import me.wheeler_shigley.www.dandelion_auctions.events.ServerLifeCycleListeners;
import net.fabricmc.api.ModInitializer;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DandelionAuctions implements ModInitializer {
	public static final String MOD_ID;
	public static final Logger LOGGER;

	public static final Style ERROR_MESSAGE_STYLE;
	public static final Compatibility LUCK_PERMS_COMPATIBILITY;
	public static final Compatibility COMMON_ECONOMY_API_COMPATIBILITY;

	/* TODO
	 ** CommonEconomy: currency configuration
	 ** Currency taking
	 ** taking-error translations/messaging
	 * sounds
	 *
	 ** Over-all Configurations
	 ** DEFAULT-EXPIRY-DURATION
	 ** DEFAULT-LISTING-LIMIT
	 ** DEFAULT CURRENCY
	 *
	 ** metadata item (top left)
	 *
	 * message when listing item (back-channeling)
	 * bypass confirmation when it's your own listing
	 * info-logging listing interaction resolutions
	 *
	 * Listing-Modes:
	 *     + sell
	 *     + auction
	 *     + order
	 * mode-colorations (name-color + lore-message):
	 *    + buy-it-now:  blue   (2)
	 *    + auction-bid: yellow (e)
	 *    + contribute:  green  (a)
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

		ERROR_MESSAGE_STYLE = Style.EMPTY.withColor(TextColor.RED);
		LUCK_PERMS_COMPATIBILITY = new LuckPermsCompatibility();
		COMMON_ECONOMY_API_COMPATIBILITY = new CommonEconomyCompatibility();
	}
}
