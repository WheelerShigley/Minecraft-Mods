package www.wheelershigley.me.commannequins.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import www.wheelershigley.me.commannequins.Commannequins;
import www.wheelershigley.me.commannequins.data.Definition;
import www.wheelershigley.me.commannequins.data.DefinitionsSave;

import java.util.concurrent.CompletableFuture;

public class DefinitionNameSuggestionProvider implements SuggestionProvider<CommandSourceStack> {
    @Override
    public CompletableFuture<Suggestions> getSuggestions(
        CommandContext<CommandSourceStack> context,
        SuggestionsBuilder builder
    ) throws CommandSyntaxException {
        for(Definition definition : DefinitionsSave.INSTANCE.getInstanceData().getDefinitions() ) {
            builder.suggest( definition.getName() );
        }
        return builder.buildFuture();
    }
}
