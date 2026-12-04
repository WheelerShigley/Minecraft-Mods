package me.wheeler_shigley.www.dandelion_auctions;

import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import me.wheeler_shigley.www.dandelion_auctions.command.AuctionHouseCommand;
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

	/* TODO
	 * footer page-arrows appear when they shouldn't (bug)
	 *
	 * LuckPerms: Expiry Length
	 * LuckPerms: Listings-Count
	 *
	 * metadata item (top left)
	 *
	 * CommonEconomy: currency configuration
	 * Currency taking
	 * taking-error translations/messaging
	 * sounds
	 *
	 * purchase confirmation
	 * shift-clicking should bypass confirmation
	 *
	 * test data-component-ed items (may cause deserialization errors?)
	 *
	 * Listing-Modes:
	 *     + sell
	 *     + auction
	 * 	   + buy (separate buy-order limits)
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
	}
}
