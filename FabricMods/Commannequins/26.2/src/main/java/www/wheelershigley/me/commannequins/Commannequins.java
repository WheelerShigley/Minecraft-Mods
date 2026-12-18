package www.wheelershigley.me.commannequins;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Commannequins implements ModInitializer {
	public static final String MOD_ID = "commannequins";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/* # TODO
	 * ## Command(s)
	 * commannequins add <name>
	 * commannequins get <name>
	 * commannequins modify <name> set-skin <uuid?: profile-identifier>
	 * commannequins modify <name> set-name <string: name>
	 * commannequins modify <name> push-command <string: command>
	 * commannequins modify <name> pop-command
	 * commannequins summon <name>
	 *
	 * ## Functionality
	 * summon mannequin with custom data
	 * on-interact with mannequin, check for custom data; attempt to apply
	 *
	 * ## Listeners
	 * Reload
	 * Initializer(s)
	 *
	 * ## Documentation
	 * ?
	 */
	@Override
	public void onInitialize() {
		// Command Registration

		// Listeners

	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
