package www.wheelershigley.me.commannequins;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import www.wheelershigley.me.commannequins.command.CommannequinsCommand;
import www.wheelershigley.me.commannequins.data.Definitions;

public class Commannequins implements ModInitializer {
	public static final String MOD_ID = "commannequins";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final transient Definitions DEFINITIONS = new Definitions();

	/* # TODO
	 * ## Command(s)
	 * persistent definitions (codec)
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
	 * ## Dependancies
	 * Polymer Language (ResourcePackUtils) (Optional Dependancy)
	 *
	 * ## Documentation
	 * ?
	 */
	@Override
	public void onInitialize() {
		// Command Registration
		CommannequinsCommand.register();
		// Listeners

	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
