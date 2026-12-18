package www.wheelershigley.me.commannequins;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import www.wheelershigley.me.commannequins.command.CommannequinsCommand;
import www.wheelershigley.me.commannequins.data.Definitions;
import www.wheelershigley.me.commannequins.event.LifeCycleListeners;

public class Commannequins implements ModInitializer {
	public static final String MOD_ID = "commannequins";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final transient Definitions DEFINITIONS = new Definitions();

	/* # TODO
	 * ## Command(s)
	 * commannequins modify <name> set-skin <uuid?: profile-identifier>
	 * commannequins modify <name> set-name <string: name>
	 * commannequins modify <name> push-command <string: command>
	 * commannequins modify <name> pop-command
	 * commannequins modify <name> clear
	 * commannequins summon <name>
	 *
	 * ## Functionality
	 * summon mannequin with custom data
	 * on-interact with mannequin, check for custom data; attempt to apply
	 * (execute as <interactor> run <command>)
	 *
	 * ## Dependancies
	 * Polymer Language (ResourcePackUtils) (Optional Dependancy)
	 *
	 * ## Documentation
	 * usage in readme
	 * clean-up admin player-messages
	 */
	@Override
	public void onInitialize() {
		CommannequinsCommand.register();
		LifeCycleListeners.register();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
