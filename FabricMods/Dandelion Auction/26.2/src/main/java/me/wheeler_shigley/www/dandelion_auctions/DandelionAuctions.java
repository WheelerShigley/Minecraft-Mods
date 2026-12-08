package me.wheeler_shigley.www.dandelion_auctions;

import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import me.wheeler_shigley.www.dandelion_auctions.api.Translation;
import me.wheeler_shigley.www.dandelion_auctions.command.AuctionHouseCommand;
import me.wheeler_shigley.www.dandelion_auctions.compatibilities.*;
import me.wheeler_shigley.www.dandelion_auctions.events.ServerLifeCycleListeners;
import net.fabricmc.api.ModInitializer;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DandelionAuctions implements ModInitializer {
	public static final String MOD_ID;
	public static final Logger LOGGER;

	public static final Compatibility LUCK_PERMS_COMPATIBILITY;
	public static final Compatibility COMMON_ECONOMY_API_COMPATIBILITY;

	/* TODO
	 ** Over-all Configurations
	 ** DEFAULT-EXPIRY-DURATION
	 ** DEFAULT-LISTING-LIMIT
	 ** DEFAULT CURRENCY
	 *
	 ** metadata item (top left)
	 *
	 ** message when listing item (back-channeling)
	 * bypass confirmation when it's your own listing
	 * info-logging listing interaction resolutions
	 * sounds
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

	public static void sendErrorMessage(ServerPlayer player, String translationKey) {
		player.sendSystemMessage(
			( new Translation(translationKey) ).withErrorStyle().toComponent()
		);
	}

	static {
		MOD_ID = "dandelion_auctions";
		LOGGER = LoggerFactory.getLogger(MOD_ID);

		LUCK_PERMS_COMPATIBILITY = new LuckPermsCompatibility();
		COMMON_ECONOMY_API_COMPATIBILITY = new CommonEconomyCompatibility();
	}
}
