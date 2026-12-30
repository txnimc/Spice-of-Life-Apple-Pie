package com.tarinoita.solsweetpotato.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Reads the part of TOML that config files use: tables, text, numbers, booleans and lists. No game classes in here. */
public final class Toml {
    /** What is wrong, and in which line. */
    public static final class ParseException extends Exception {
        ParseException(int line, String message) {
            super("line " + line + ": " + message);
        }
    }

    private final String text;
    private int at;

    private Toml(String text) {
        this.text = text;
    }

    /** Every value by its full name, such as "Benefits.thresholds": a String, Boolean, Double or a List of those. */
    public static Map<String, Object> parse(String text) throws ParseException {
        return new Toml(text.startsWith("\uFEFF") ? text.substring(1) : text).file();
    }

    private Map<String, Object> file() throws ParseException {
        Map<String, Object> values = new LinkedHashMap<>();
        String table = "";
        while (true) {
            skip();
            if (at >= text.length()) return values;
            if (peek() == '[') {
                at++;
                table = key() + ".";
                expect(']');
            } else {
                String key = key();
                expect('=');
                values.put(table + key, value());
            }
        }
    }

    private String key() throws ParseException {
        StringBuilder key = new StringBuilder();
        while (true) {
            blanks();
            char c = peek();
            if (c == '"' || c == '\'') {
                key.append(string());
            } else {
                int start = at;
                while (at < text.length() && (Character.isLetterOrDigit(peek()) || peek() == '_' || peek() == '-')) at++;
                if (at == start) throw error("a name was expected");
                key.append(text, start, at);
            }
            blanks();
            if (peek() != '.') return key.toString();
            at++;
            key.append('.');
        }
    }

    private Object value() throws ParseException {
        skip();
        char c = peek();
        if (c == '"' || c == '\'') return string();
        if (c == '[') {
            at++;
            List<Object> list = new ArrayList<>();
            while (true) {
                skip();
                if (peek() == ']') {
                    at++;
                    return list;
                }
                list.add(value());
                skip();
                if (peek() == ',') at++;
                else if (peek() != ']') throw error("a comma or ] was expected");
            }
        }
        int start = at;
        while (at < text.length() && ",]#\r\n\t ".indexOf(peek()) < 0) at++;
        String word = text.substring(start, at);
        if (word.equals("true")) return true;
        if (word.equals("false")) return false;
        try {
            return Double.valueOf(word.replace("_", ""));
        } catch (NumberFormatException e) {
            throw error("can't read the value '" + word + "'");
        }
    }

    private String string() throws ParseException {
        char quote = text.charAt(at++);
        StringBuilder string = new StringBuilder();
        while (true) {
            char c = peek();
            if (c == 0 || c == '\n') throw error("a closing " + quote + " is missing");
            at++;
            if (c == quote) return string.toString();
            if (c != '\\' || quote == '\'') {
                string.append(c);
                continue;
            }
            char escaped = peek();
            at++;
            switch (escaped) {
                case 'n' -> string.append('\n');
                case 't' -> string.append('\t');
                case 'r' -> string.append('\r');
                case '"', '\\' -> string.append(escaped);
                case 'u' -> {
                    try {
                        string.append((char) Integer.parseInt(text.substring(at, at + 4), 16));
                    } catch (RuntimeException e) {
                        throw error("bad \\u in a text");
                    }
                    at += 4;
                }
                default -> throw error("unknown \\" + escaped + " in a text");
            }
        }
    }

    /** 0 at the end of the file. */
    private char peek() {
        return at < text.length() ? text.charAt(at) : 0;
    }

    private void blanks() {
        while (peek() == ' ' || peek() == '\t') at++;
    }

    /** Blank space, line ends and comments. */
    private void skip() {
        while (at < text.length()) {
            if (peek() == '#') while (at < text.length() && peek() != '\n') at++;
            else if (Character.isWhitespace(peek())) at++;
            else return;
        }
    }

    private void expect(char c) throws ParseException {
        blanks();
        if (peek() != c) throw error("'" + c + "' was expected");
        at++;
    }

    private ParseException error(String message) {
        int line = 1;
        for (int i = 0; i < Math.min(at, text.length()); i++) if (text.charAt(i) == '\n') line++;
        return new ParseException(line, message);
    }

    /** A value the way {@link #parse} reads it. */
    public static String write(Object value) {
        if (value instanceof String string) {
            return '"' + string.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t") + '"';
        }
        if (value instanceof List<?> list) {
            StringBuilder out = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) out.append(i == 0 ? "" : ", ").append(write(list.get(i)));
            return out.append(']').toString();
        }
        return String.valueOf(value);
    }
}
