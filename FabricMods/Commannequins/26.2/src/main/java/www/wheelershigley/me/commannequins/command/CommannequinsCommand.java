package www.wheelershigley.me.commannequins.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import www.wheelershigley.me.commannequins.Commannequins;
import www.wheelershigley.me.commannequins.data.Definition;
import www.wheelershigley.me.commannequins.data.DefinitionsSave;

import static www.wheelershigley.me.commannequins.helper.MessageHelper.*;

public class CommannequinsCommand {
    private static final String
        ROOT = Commannequins.MOD_ID,
        ADD = "add",
        GET = "get",
        LIST = "list",
        MODIFY = "modify",
        NAME = "name",
        SET_NAME = "set-name",
        CLEAR = "clear",
        USERNAME = "username"
    ;

    private static final Command<CommandSourceStack> ADD_COMMAND = (source) -> {
        final String _NAME = StringArgumentType.getString(source, NAME);
        boolean success = DefinitionsSave.INSTANCE.getInstanceData().add(_NAME);

        ServerPlayer player = source.getSource().getPlayer();
        if(!success) {
            sendErrorMessage(player, "message.commannequins.duplicate");
            return 0;
        }
        sendMessage(player, "message.commannequins.added", _NAME);
        DefinitionsSave.INSTANCE.save();
        return 0;
    };
    private static final Command<CommandSourceStack> GET_COMMAND = (source) -> {
        final String _NAME = StringArgumentType.getString(source, NAME);
        final Definition DEFINITION = DefinitionsSave.INSTANCE.getInstanceData().getDefinition(_NAME);

        ServerPlayer player = source.getSource().getPlayer();
        if(DEFINITION == null) {
            sendErrorMessage(player, "message.commannequins.not_found");
        } else {
            sendMessage(player, "message.commannequins.found", DEFINITION.toString() );
        }

        return 0;
    };
    private static final Command<CommandSourceStack> LIST_COMMAND = (source) -> {
        StringBuilder stringBuilder = new StringBuilder();

        int size = 0;
        for(Definition definition : DefinitionsSave.INSTANCE.getInstanceData().getDefinitions() ) {
            if(size != 0) {
                stringBuilder.append("\n");
            }
            stringBuilder.append( definition.getName() );
            size++;
        }

        ServerPlayer player = source.getSource().getPlayer();
        if(stringBuilder.length() <= 0) {
            sendMessage(player, "message.commannequins.empty");
        } else {
            sendMessage(player, "message.commannequins.list", stringBuilder.toString() );
        }
        return 0;
    };
    private static final Command<CommandSourceStack> SET_USERNAME_COMMAND = (source) -> {
        final String _NAME = StringArgumentType.getString(source, NAME);
        final String _USERNAME = StringArgumentType.getString(source, USERNAME);

        final Definition _DEFINITION = DefinitionsSave.INSTANCE.getInstanceData().getDefinition(_NAME);
        ServerPlayer player = source.getSource().getPlayer();
        if(_DEFINITION == null) {
            sendErrorMessage(player, "message.commannequins.not_found");
            return 0;
        }
        _DEFINITION.setUsername(_USERNAME);
        sendMessage(player, "message.commannequins.set_username", _NAME, _USERNAME);
        return 0;
    };
    private static final Command<CommandSourceStack> CLEAR_COMMAND = (source) -> {
        final String _NAME = StringArgumentType.getString(source, NAME);

        final Definition _DEFINITION = DefinitionsSave.INSTANCE.getInstanceData().getDefinition(_NAME);
        ServerPlayer player = source.getSource().getPlayer();
        if(_DEFINITION == null) {
            sendErrorMessage(player, "message.commannequins.not_found");
            return 0;
        }
        _DEFINITION.clear();
        sendMessage(player, "message.commannequins.clear", _DEFINITION.getName() );
        return 0;
    };

    private static boolean isOperator(CommandSourceStack source) {
        return source.permissions().hasPermission(Permissions.COMMANDS_ADMIN);
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register(
            (dispatcher, _, _) -> {
                DefinitionNameSuggestionProvider namesSuggester = new DefinitionNameSuggestionProvider();

                dispatcher.register(
                    Commands
                        .literal(ROOT)
                        .requires(CommannequinsCommand::isOperator)
                        .then(
                            Commands.literal(ADD).then(
                                Commands.argument(NAME, StringArgumentType.string() ).executes(ADD_COMMAND)
                            )
                        )
                        .then(
                            Commands.literal(GET).then(
                                Commands
                                    .argument(NAME, StringArgumentType.string() )
                                    .suggests(namesSuggester)
                                    .executes(GET_COMMAND)
                            )
                        )
                        .then(
                            Commands.literal(LIST).executes(LIST_COMMAND)
                        )
                        .then(
                            Commands.literal(MODIFY).then(
                                Commands
                                    .argument(NAME, StringArgumentType.string() )
                                    .suggests(namesSuggester)
                                    .then(
                                        Commands
                                            .literal(SET_NAME)
                                            .then(
                                                Commands.argument(USERNAME, StringArgumentType.string() ).executes(SET_USERNAME_COMMAND)
                                            )
                                    )
                                    .then(
                                        Commands.literal(CLEAR).executes(CLEAR_COMMAND)
                                    )
                            )
                        )
                );
            }
        );
    }
}
