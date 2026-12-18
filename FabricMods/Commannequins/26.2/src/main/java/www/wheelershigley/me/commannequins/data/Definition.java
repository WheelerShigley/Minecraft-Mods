package www.wheelershigley.me.commannequins.data;

import java.util.LinkedList;

public class Definition {
    private final String NAME;
    private final LinkedList<String> COMMANDS;

    public Definition(String name) {
        this.NAME = name;
        this.COMMANDS = new LinkedList<>();
    }
    public Definition(String name, LinkedList<String> commands) {
        this.NAME = name;
        this.COMMANDS = commands;
    }

    public String getName() {
        return NAME;
    }
    public LinkedList<String> getCommands() {
        return COMMANDS;
    }

    public void pushCommand(String command) {
        COMMANDS.add(command);
    }
    public String popCommand() {
        return COMMANDS.removeLast();
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(NAME).append(": [");

        int size = 0;
        for(String command : COMMANDS) {
            stringBuilder.append("\n    ").append(command);
            size++;
        }
        if(0 < size) {
            stringBuilder.append("\n");
        }

        stringBuilder.append(']');
        return stringBuilder.toString();
    }
}
