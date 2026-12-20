package www.wheelershigley.me.commannequins.data;

import java.util.LinkedList;

public class Definition {
    private final String NAME;
    private final LinkedList<String> COMMANDS;
    private String USERNAME;

    public Definition(String name) {
        this.NAME = name;
        this.USERNAME = name;
        this.COMMANDS = new LinkedList<>();
    }
    public Definition(String name, LinkedList<String> commands) {
        this.NAME = name;
        this.USERNAME = name;
        this.COMMANDS = commands;
    }

    public String getName() {
        return NAME;
    }
    public String getUsername() {
        if(USERNAME == null) {
            return NAME;
        }
        return USERNAME;
    }
    public LinkedList<String> getCommands() {
        return COMMANDS;
    }

    public void setUsername(String username) {
        this.USERNAME = username;
    }

    public void pushCommand(String command) {
        COMMANDS.add(command);
    }
    public String popCommand() {
        return COMMANDS.removeLast();
    }
    public void clear() {
        COMMANDS.clear();
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();

        stringBuilder.append(NAME);
        if( !NAME.equals(USERNAME) ) {
            stringBuilder.append(" (\"").append(USERNAME).append("\") ");
        }
        stringBuilder.append(": [");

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
