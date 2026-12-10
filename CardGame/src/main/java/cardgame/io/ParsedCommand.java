package cardgame.io;

public record ParsedCommand(
        CommandType type,
        String rawVerb,
        Integer primaryIndex,
        String secondaryArg,
        String errorMessage
) {
    public static ParsedCommand simple(CommandType type, String rawVerb) {
        return new ParsedCommand(type, rawVerb, null, null, null);
    }

    public static ParsedCommand withIndex(CommandType type, String rawVerb, int index) {
        return new ParsedCommand(type, rawVerb, index, null, null);
    }

    public static ParsedCommand withIndexAndArg(
            CommandType type,
            String rawVerb,
            int index,
            String secondaryArg
    ) {
        return new ParsedCommand(type, rawVerb, index, secondaryArg, null);
    }

    public static ParsedCommand empty() {
        return new ParsedCommand(CommandType.EMPTY, "", null, null, null);
    }

    public static ParsedCommand unknown(String rawVerb) {
        return new ParsedCommand(
                CommandType.UNKNOWN,
                rawVerb,
                null,
                null,
                "Unknown command: '" + rawVerb + "'. Type 'help' to see valid commands."
        );
    }

    public static ParsedCommand invalid(String rawVerb, String errorMessage) {
        return new ParsedCommand(CommandType.INVALID, rawVerb, null, null, errorMessage);
    }

    public boolean isGlobal() {
        return type == CommandType.DECK
                || type == CommandType.SAVE
                || type == CommandType.LOAD
                || type == CommandType.HELP
                || type == CommandType.QUIT;
    }
}