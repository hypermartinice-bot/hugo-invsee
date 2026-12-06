package de.hugo.invsee;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class OpponentParser {
    private static final Pattern MESSAGE = Pattern.compile(
            "^\\s*\\[\\s*hugosmp\\s*\\]\\s*(?:gegner\\s+gefunden|du\\s+k(?:ä|ae)mpfst\\s+(?:jetzt\\s+)?gegen)"
                    + "(?:\\.{2,}|…|[\\s:!\\-»>\\[(])+(\\.?[A-Za-z0-9_]{3,16})(?![A-Za-z0-9_])",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private OpponentParser() {
    }

    /** Liefert den Spielernamen aus einer Hugosmp-Chatmeldung oder null. */
    public static String parse(String text) {
        Matcher m = MESSAGE.matcher(text.replaceAll("§.", ""));
        return m.find() ? m.group(1) : null;
    }
}
