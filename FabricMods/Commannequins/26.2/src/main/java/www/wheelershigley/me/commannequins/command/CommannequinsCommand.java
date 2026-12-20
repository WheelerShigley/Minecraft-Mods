package www.wheelershigley.me.commannequins.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import www.wheelershigley.me.commannequins.Commannequin;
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
        SUMMON = "summon",
        SET_NAME = "set-name",
        CLEAR = "clear",
        PUSH = "push",
        POP = "pop",
        COMMAND = "command",
        NAME = "name",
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

        final ServerPlayer player = source.getSource().getPlayer();
        final Definition DEFINITION = getDefinition(_NAME, player);

        if(DEFINITION != null) {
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

        ServerPlayer player = source.getSource().getPlayer();
        final Definition DEFINITION = getDefinition(_NAME, player);
        if(DEFINITION == null) {
            return 0;
        }

        DEFINITION.setUsername(_USERNAME);
        sendMessage(player, "message.commannequins.set_username", _NAME, _USERNAME);
        return 0;
    };
    private static final Command<CommandSourceStack> CLEAR_COMMAND = (source) -> {
        final String _NAME = StringArgumentType.getString(source, NAME);

        ServerPlayer player = source.getSource().getPlayer();
        final Definition DEFINITION = getDefinition(_NAME, player);
        if(DEFINITION == null) {
            return 0;
        }

        DEFINITION.clear();
        sendMessage(player, "message.commannequins.clear", DEFINITION.getName() );
        return 0;
    };
    private static final Command<CommandSourceStack> PUSH_COMMAND = (source) -> {
        final String _NAME = StringArgumentType.getString(source, NAME);
        final String _COMMAND = StringArgumentType.getString(source, COMMAND);

        ServerPlayer player = source.getSource().getPlayer();
        final Definition DEFINITION = getDefinition(_NAME, player);
        if(DEFINITION == null) {
            return 0;
        }

        DEFINITION.pushCommand(_COMMAND);
        sendMessage(player, "message.commannequins.push_command", _COMMAND, _NAME);
        return 0;
    };
    private static final Command<CommandSourceStack> POP_COMMAND = (source) -> {
        final String _NAME = StringArgumentType.getString(source, NAME);

        ServerPlayer player = source.getSource().getPlayer();
        final Definition DEFINITION = getDefinition(_NAME, player);
        if(DEFINITION == null) {
            return 0;
        }

        DEFINITION.popCommand();
        sendMessage(player, "message.commannequins.pop_command", _NAME);
        return 0;
    };
    private static final Command<CommandSourceStack> SUMMON_COMMAND = (source) -> {
        final String _NAME = StringArgumentType.getString(source, NAME);

        ServerPlayer player = source.getSource().getPlayer();
        if(player == null) {
            return 0;
        }
        final Definition DEFINITION = getDefinition(_NAME, player);
        if(DEFINITION == null) {
            return 0;
        }

        Commannequin.summon(player, DEFINITION);
        return 0;
    };

    private static Definition getDefinition(
        @NotNull  String name,
        @Nullable ServerPlayer player
    ) {
        final Definition _DEFINITION = DefinitionsSave.INSTANCE.getInstanceData().getDefinition(name);
        if(_DEFINITION == null) {
            sendErrorMessage(player, "message.commannequins.not_found");
            return null;
        }
        return _DEFINITION;
    }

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
                                        Commands.literal(PUSH).then(
                                            Commands.argument(COMMAND, StringArgumentType.greedyString() ).executes(PUSH_COMMAND)
                                        )
                                    )
                                    .then(
                                        Commands.literal(POP).executes(POP_COMMAND)
                                    )
                                    .then(
                                        Commands.literal(CLEAR).executes(CLEAR_COMMAND)
                                    )
                            )
                        )
                        .then(
                            Commands.literal(SUMMON).then(
                                Commands
                                    .argument(NAME, StringArgumentType.string() )
                                    .suggests(namesSuggester)
                                    .executes(SUMMON_COMMAND)
                            )
                        )
                );
            }
        );
    }
}
