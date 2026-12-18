package www.wheelershigley.me.commannequins.data;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class Definitions {
    private final List<Definition> DEFINITIONS = new ArrayList<>();

    public Definitions() {}
    public Definitions(List<Definition> definitions) {
        DEFINITIONS.addAll(definitions);
    }

    public List<Definition> getDefinitions() {
        return DEFINITIONS;
    }
    public @Nullable Definition getDefinition(String name) {
        for(Definition definition : DEFINITIONS) {
            if( definition.getName().equals(name) ) {
                return definition;
            }
        }
        return null;
    }

    public boolean add(Definition definition) {
        return DEFINITIONS.add(definition);
    }
    public boolean remove(Definition definition) {
        return DEFINITIONS.remove(definition);
    }
}
