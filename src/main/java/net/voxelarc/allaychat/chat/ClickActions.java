package net.voxelarc.allaychat.chat;

import net.kyori.adventure.text.event.ClickEvent;

import java.util.Locale;

/**
 * Maps the click actions configured in format.yml to Adventure 5 click events.
 * <p>
 * Adventure 5 (Paper 26.x) replaced the ClickEvent.Action enum with typed actions,
 * so ClickEvent.Action.valueOf(String) and ClickEvent.clickEvent(Action, String) no longer exist.
 */
final class ClickActions {

    private ClickActions() {
    }

    /**
     * @return the action for a format.yml name such as "RUN_COMMAND", or null if it is not supported
     */
    static ClickEvent.Action<?> parse(String name) {
        if (name == null) return null;
        return switch (name.trim().toUpperCase(Locale.ROOT)) {
            case "SUGGEST_COMMAND" -> ClickEvent.Action.SUGGEST_COMMAND;
            case "RUN_COMMAND" -> ClickEvent.Action.RUN_COMMAND;
            case "OPEN_URL" -> ClickEvent.Action.OPEN_URL;
            case "OPEN_FILE" -> ClickEvent.Action.OPEN_FILE;
            case "COPY_TO_CLIPBOARD" -> ClickEvent.Action.COPY_TO_CLIPBOARD;
            default -> null;
        };
    }

    /**
     * @return a click event of the given action carrying the given text; unknown actions suggest the text
     */
    static ClickEvent<?> create(ClickEvent.Action<?> action, String value) {
        if (action == ClickEvent.Action.RUN_COMMAND) return ClickEvent.runCommand(value);
        if (action == ClickEvent.Action.OPEN_URL) {
            // Adventure 5 rejects values that are not valid URIs; don't let a bad URL break chat formatting.
            try {
                return ClickEvent.openUrl(value);
            } catch (IllegalArgumentException e) {
                return ClickEvent.suggestCommand(value);
            }
        }
        if (action == ClickEvent.Action.OPEN_FILE) return ClickEvent.openFile(value);
        if (action == ClickEvent.Action.COPY_TO_CLIPBOARD) return ClickEvent.copyToClipboard(value);
        return ClickEvent.suggestCommand(value);
    }

}
