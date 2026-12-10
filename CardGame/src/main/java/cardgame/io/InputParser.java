package cardgame.io;

public class InputParser {

    public ParsedCommand parse(String rawInput) {
        String trimmed = (rawInput == null) ? "" : rawInput.trim();
        if (trimmed.isEmpty()) {
            return ParsedCommand.empty();
        }

        String[] parts = trimmed.split("\\s+");
        String verb = parts[0].toLowerCase();

        return switch (verb) {
            case "play" -> parsePlay(verb, parts);
            case "pick" -> parsePick(verb, parts);
            case "upgrade" -> parseUpgrade(verb, parts);
            case "end" -> ParsedCommand.simple(CommandType.END, verb);
            case "undo" -> ParsedCommand.simple(CommandType.UNDO, verb);
            case "skip" -> ParsedCommand.simple(CommandType.SKIP, verb);
            case "deck" -> ParsedCommand.simple(CommandType.DECK, verb);
            case "save" -> ParsedCommand.simple(CommandType.SAVE, verb);
            case "load" -> ParsedCommand.simple(CommandType.LOAD, verb);
            case "help" -> ParsedCommand.simple(CommandType.HELP, verb);
            case "quit" -> ParsedCommand.simple(CommandType.QUIT, verb);
            default -> ParsedCommand.unknown(verb);
        };
    }

    private ParsedCommand parsePlay(String verb, String[] parts) {
        if (parts.length < 2) {
            return ParsedCommand.invalid(verb, "Usage: play <card#>");
        }
        try {
            int cardNumber = Integer.parseInt(parts[1]);
            return ParsedCommand.withIndex(CommandType.PLAY, verb, cardNumber);
        } catch (NumberFormatException e) {
            return ParsedCommand.invalid(verb, "Invalid card number: '" + parts[1] + "'. Usage: play <card#>");
        }
    }

    private ParsedCommand parsePick(String verb, String[] parts) {
        if (parts.length < 2) {
            return ParsedCommand.invalid(verb, "Usage: pick <choice#>");
        }
        try {
            int choiceNumber = Integer.parseInt(parts[1]);
            return ParsedCommand.withIndex(CommandType.PICK, verb, choiceNumber);
        } catch (NumberFormatException e) {
            return ParsedCommand.invalid(verb, "Invalid choice number: '" + parts[1] + "'.");
        }
    }

    private ParsedCommand parseUpgrade(String verb, String[] parts) {
        if (parts.length < 3) {
            return ParsedCommand.invalid(
                    verb,
                    "Usage: upgrade <deck#> <damage|block|cost> (use 'deck' to see card numbers)"
            );
        }
        try {
            int deckNumber = Integer.parseInt(parts[1]);
            return ParsedCommand.withIndexAndArg(CommandType.UPGRADE, verb, deckNumber, parts[2].toLowerCase());
        } catch (NumberFormatException e) {
            return ParsedCommand.invalid(verb, "Invalid deck card number: '" + parts[1] + "'.");
        }
    }
}