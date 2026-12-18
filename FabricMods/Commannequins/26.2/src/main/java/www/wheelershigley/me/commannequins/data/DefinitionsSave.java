package www.wheelershigley.me.commannequins.data;

import com.google.common.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;

public class DefinitionsSave implements Codec< Definitions, List<Definition> > {
    public  static final DefinitionsSave INSTANCE = new DefinitionsSave();
    private static final Definitions DEFINITIONS = INSTANCE.load();

    public static void initialize() {}

    @Override
    public Definitions getDefaultCodec() {
        Definition EXAMPLE_DEFINITION = new Definition("example");
        EXAMPLE_DEFINITION.pushCommand("say 1");
        EXAMPLE_DEFINITION.pushCommand("say 2");

        Definitions DEFINITIONS = getEmptyData();
        DEFINITIONS.add(EXAMPLE_DEFINITION);
        return DEFINITIONS;
    }

    @Override
    public Definitions getEmptyData() {
        return new Definitions();
    }

    @Override
    public Definitions getInstanceData() {
        return DEFINITIONS;
    }

    @Override
    public Type getDataType() {
        return new TypeToken< List<Definition> >() {}.getType();
    }

    @Override
    public String getConfigName() {
        return "commannequins.json";
    }
}
