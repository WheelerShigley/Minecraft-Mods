package www.wheelershigley.me.commannequins.data;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class Definitions implements Savable< List<Definition> > {
    private final List<Definition> DEFINITIONS = new ArrayList<>();

    public Definitions() {}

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
        if( DEFINITIONS.contains(definition) ) {
            return false;
        }
        return DEFINITIONS.add(definition);
    }
    public boolean add(String name) {
        for(Definition definition : DEFINITIONS) {
            if( definition.getName().equals(name) ) {
                return false;
            }
        }
        return DEFINITIONS.add( new Definition(name) );
    }
    public boolean remove(Definition definition) {
        return DEFINITIONS.remove(definition);
    }

    @Override
    public List<Definition> getData() {
        return DEFINITIONS;
    }

    @Override
    public void setData(List<Definition> data) {
        this.DEFINITIONS.clear();
        this.DEFINITIONS.addAll(data);
    }
}
