package com.tarinoita.solsweetpotato.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TomlTest {
    private static final Options OPTIONS = new Options()
        .add("Benefits", "thresholds", List.of(1.0, 2.5), "Ascending.")
        .add("Benefits", "list", List.of("a,b,1"), "Text.", "", "More text.")
        .add("Advanced", "size", 32, 1, 1000, "A number.")
        .add("Advanced", "part", 0.5, 0, 1, "A fraction.")
        .add("Advanced", "on", true, "A switch.");

    @Test
    void readsWhatForgeWrote() throws Exception {
        Map<String, Object> values = Toml.parse("\r\n[Benefits]\r\n\t#A list of \"things\"\r\n\t# = [\r\n\tthresholds = [2.0, 5.0]\r\n\tlist = [\"attribute,generic.max_health,1;effect,haste,0\", 'x']\r\n"
            + "\t#Range: 0 ~ 1000\r\n\tmin = 0\r\n\r\n[Advanced]\r\n\ton = false\r\n\tpart = 1.0E-4\r\n");
        assertEquals(List.of(2.0, 5.0), values.get("Benefits.thresholds"));
        assertEquals(List.of("attribute,generic.max_health,1;effect,haste,0", "x"), values.get("Benefits.list"));
        assertEquals(0.0, values.get("Benefits.min"));
        assertEquals(false, values.get("Advanced.on"));
        assertEquals(1.0E-4, values.get("Advanced.part"));
    }

    @Test
    void readsWhatPeopleWrite() throws Exception {
        Map<String, Object> values = Toml.parse("\uFEFFtop=1_000\n[ a . \"b c\" ]\nlist = [ # first\n  \"x # y\", # why\n  'C:\\d',\n]\nescaped = \"q\\\"\\\\\\u0041\\n\"");
        assertEquals(1000.0, values.get("top"));
        assertEquals(List.of("x # y", "C:\\d"), values.get("a.b c.list"));
        assertEquals("q\"\\A\n", values.get("a.b c.escaped"));
    }

    @Test
    void saysWhereItIsBroken() {
        for (String text : List.of("a = 1\nb = [1, 2", "a = 1\nb = \"x", "a = 1\nb 2", "a = 1\nb = yes", "a = 1\nb = [1 2]", "a = 1\n[b", "a = 1\nb = \"\\u00\"", "a = 1\nb =")) {
            Toml.ParseException e = assertThrows(Toml.ParseException.class, () -> Toml.parse(text), text);
            assertTrue(e.getMessage().startsWith("line 2:"), e.getMessage());
        }
    }

    @Test
    void writtenAndReadAgainIsTheSame() throws Exception {
        List<String> problems = new ArrayList<>();
        Map<String, Object> values = OPTIONS.read(Toml.parse("[Benefits]\nlist = [\"q\\\"\\\\\", \"\"]\n[Advanced]\nsize = 7\npart = 0.123456789"), problems);
        for (boolean comments : new boolean[] {true, false}) {
            Map<String, Object> file = Toml.parse(OPTIONS.write(values, comments));
            assertTrue(OPTIONS.complete(file));
            assertEquals(values, OPTIONS.read(file, problems));
        }
        assertEquals(7, values.get("Advanced.size"));
        assertEquals(List.of(1.0, 2.5), values.get("Benefits.thresholds"));
        assertTrue(problems.isEmpty(), problems.toString());
    }

    @Test
    void wrongValuesBecomeTheDefault() throws Exception {
        List<String> problems = new ArrayList<>();
        Map<String, Object> file = Toml.parse("[Benefits]\nthresholds = [1, \"two\", 3]\nlist = \"a\"\n[Advanced]\nsize = 5000\npart = true\non = 1");
        Map<String, Object> values = OPTIONS.read(file, problems);
        assertFalse(OPTIONS.complete(Map.of()));
        assertEquals(List.of(1.0, 3.0), values.get("Benefits.thresholds"));
        assertEquals(List.of("a,b,1"), values.get("Benefits.list"));
        assertEquals(1000, values.get("Advanced.size"));
        assertEquals(0.5, values.get("Advanced.part"));
        assertEquals(true, values.get("Advanced.on"));
        assertEquals(5, problems.size(), problems.toString());
    }
}
