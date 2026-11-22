package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class JsonPrettyPrinterTest {

    // ---------- prettyPrint basic edge cases ----------
    @Test
    public void testPrettyPrint_NullAndEmpty() {
        assertNull(JsonPrettyPrinter.prettyPrint(null));
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));
    }

    // ---------- prettyPrint primitive handling ----------
    @Test
    public void testPrettyPrint_PrimitiveValues() {
        // null literal
        assertEquals("null", JsonPrettyPrinter.prettyPrint("null"));

        // booleans
        assertEquals("true", JsonPrettyPrinter.prettyPrint("true"));
        assertEquals("false", JsonPrettyPrinter.prettyPrint("false"));

        // numbers
        assertEquals("123", JsonPrettyPrinter.prettyPrint("123"));
        assertEquals("-45.67", JsonPrettyPrinter.prettyPrint("-45.67"));
        assertEquals("1e10", JsonPrettyPrinter.prettyPrint("1e10"));

        // quoted strings (including escaped quotes)
        assertEquals("\"simple\"", JsonPrettyPrinter.prettyPrint("\"simple\""));
        assertEquals("\"with \\\"escaped\\\" quotes\"", JsonPrettyPrinter.prettyPrint("\"with \\\"escaped\\\" quotes\""));
    }

    // ---------- prettyPrint simple object ----------
    @Test
    public void testPrettyPrint_SimpleObject() {
        String compact = "{\"a\":1}";
        String expected = "{\n  \"a\":1\n}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    // ---------- prettyPrint empty object and array ----------
    @Test
    public void testPrettyPrint_EmptyStructures() {
        assertEquals("{}", JsonPrettyPrinter.prettyPrint("{}"));
        assertEquals("[]", JsonPrettyPrinter.prettyPrint("[]"));
    }

    // ---------- prettyPrint nested structures ----------
    @Test
    public void testPrettyPrint_NestedObjectAndArray() {
        String compact = "{\"a\":[1,2,3],\"b\":{\"c\":null}}";
        String expected =
                "{\n" +
                "  \"a\":[\n" +
                "    1,\n" +
                "    2,\n" +
                "    3\n" +
                "  ],\n" +
                "  \"b\":{\n" +
                "    \"c\":null\n" +
                "  }\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    // ---------- prettyPrint string containing JSON syntax characters ----------
    @Test
    public void testPrettyPrint_StringWithJsonChars() {
        String compact = "{\"msg\":\"{[\\\"key\\\":value],}\"}";
        // The inner string must stay exactly as‑is; only outer structure is formatted.
        String expected =
                "{\n" +
                "  \"msg\":\"{[\\\"key\\\":value],}\"\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    // ---------- prettyPrint handling of escaped backslashes ----------
    @Test
    public void testPrettyPrint_EscapedBackslashesInString() {
        String compact = "{\"path\":\"C:\\\\temp\\\\file.txt\"}";
        String expected =
                "{\n" +
                "  \"path\":\"C:\\\\temp\\\\file.txt\"\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    // ---------- prettyPrint commas and colon spacing ----------
    @Test
    public void testPrettyPrint_CommaAndColonBehaviour() {
        String compact = "{\"x\":1,\"y\":2}";
        String expected =
                "{\n" +
                "  \"x\":1,\n" +
                "  \"y\":2\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    // ---------- isJsonNull (private) ----------
    @Test
    public void testIsJsonNull_Private() throws Exception {
        Method m = JsonPrettyPrinter.class.getDeclaredMethod("isJsonNull", String.class);
        m.setAccessible(true);
        assertTrue((Boolean) m.invoke(null, "null"));
        assertFalse((Boolean) m.invoke(null, "NULL"));
        assertFalse((Boolean) m.invoke(null, "\"null\""));
    }

    // ---------- isJsonBoolean (private) ----------
    @Test
    public void testIsJsonBoolean_Private() throws Exception {
        Method m = JsonPrettyPrinter.class.getDeclaredMethod("isJsonBoolean", String.class);
        m.setAccessible(true);
        assertTrue((Boolean) m.invoke(null, "true"));
        assertTrue((Boolean) m.invoke(null, "false"));
        assertFalse((Boolean) m.invoke(null, "True"));
        assertFalse((Boolean) m.invoke(null, "0"));
    }

    // ---------- isJsonNumber (private) ----------
    @Test
    public void testIsJsonNumber_Private() throws Exception {
        Method m = JsonPrettyPrinter.class.getDeclaredMethod("isJsonNumber", String.class);
        m.setAccessible(true);
        assertTrue((Boolean) m.invoke(null, "0"));
        assertTrue((Boolean) m.invoke(null, "-12.34"));
        assertTrue((Boolean) m.invoke(null, "6.022e23"));
        assertFalse((Boolean) m.invoke(null, "123abc"));
        assertFalse((Boolean) m.invoke(null, "\"123\""));
    }

    // ---------- isJsonString (private) ----------
    @Test
    public void testIsJsonString_Private() throws Exception {
        Method m = JsonPrettyPrinter.class.getDeclaredMethod("isJsonString", String.class);
        m.setAccessible(true);
        assertTrue((Boolean) m.invoke(null, "\"hello\""));
        assertTrue((Boolean) m.invoke(null, "\"\""));
        assertFalse((Boolean) m.invoke(null, "hello"));
        assertFalse((Boolean) m.invoke(null, "\"unclosed"));
        assertFalse((Boolean) m.invoke(null, "unclosed\""));
    }

    // ---------- isNextCharClosing (private) ----------
    @Test
    public void testIsNextCharClosing_Private() throws Exception {
        Method m = JsonPrettyPrinter.class.getDeclaredMethod("isNextCharClosing", String.class, int.class);
        m.setAccessible(true);
        String json = "{\"a\":[]}";
        // index of '[' is 5, next non‑whitespace char is ']'
        assertTrue((Boolean) m.invoke(null, json, 5));

        json = "{\"a\":[1,2]}";
        // index of '[' is 5, next non‑whitespace char is '1' (not closing)
        assertFalse((Boolean) m.invoke(null, json, 5));
    }

    // ---------- isPrevCharOpening (private) ----------
    @Test
    public void testIsPrevCharOpening_Private() throws Exception {
        Method m = JsonPrettyPrinter.class.getDeclaredMethod("isPrevCharOpening", String.class, int.class);
        m.setAccessible(true);
        String json = "{\"a\":[]}";
        // index of ']' is 7, previous non‑whitespace char is '['
        assertTrue((Boolean) m.invoke(null, json, 7));

        json = "{\"a\":[1]}";
        // index of ']' is 9, previous non‑whitespace char is '1'
        assertFalse((Boolean) m.invoke(null, json, 9));
    }

    // ---------- appendIndentation (private) ----------
    @Test
    public void testAppendIndentation_Private() throws Exception {
        Method m = JsonPrettyPrinter.class.getDeclaredMethod("appendIndentation", StringBuilder.class, int.class);
        m.setAccessible(true);
        StringBuilder sb = new StringBuilder();
        // indentLevel = 0 -> no spaces
        m.invoke(null, sb, 0);
        assertEquals("", sb.toString());

        // indentLevel = 1 -> 2 spaces
        m.invoke(null, sb, 1);
        assertEquals("  ", sb.toString());

        // indentLevel = 3 -> 6 additional spaces
        m.invoke(null, sb, 3);
        assertEquals("  " + "      ", sb.toString()); // total 8 spaces
    }

    // ---------- prettyPrint complex mix with whitespace in input ----------
    @Test
    public void testPrettyPrint_InputWithIrregularWhitespace() {
        String compact = " { \"x\" : [ 1 , {\"y\":2} ] } ";
        // The printer first trims, then formats.
        String expected =
                "{\n" +
                "  \"x\":[\n" +
                "    1,\n" +
                "    {\n" +
                "      \"y\":2\n" +
                "    }\n" +
                "  ]\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    // ---------- prettyPrint ensures colon does not add extra space ----------
    @Test
    public void testPrettyPrint_ColonNoSpace() {
        String compact = "{\"key\":\"value\"}";
        String expected =
                "{\n" +
                "  \"key\":\"value\"\n" +
                "}";
        String result = JsonPrettyPrinter.prettyPrint(compact);
        // Verify that there is no space after the colon before the opening quote of the value.
        assertTrue(result.contains("\":\"value\""));
        assertEquals(expected, result);
    }

    // ---------- prettyPrint large nested array ----------
    @Test
    public void testPrettyPrint_LargeNestedArray() {
        String compact = "[[1,2],[3,4],[5,6]]";
        String expected =
                "[\n" +
                "  [\n" +
                "    1,\n" +
                "    2\n" +
                "  ],\n" +
                "  [\n" +
                "    3,\n" +
                "    4\n" +
                "  ],\n" +
                "  [\n" +
                "    5,\n" +
                "    6\n" +
                "  ]\n" +
                "]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    // ---------- prettyPrint does not alter content inside strings ----------
    @Test
    public void testPrettyPrint_StringContentPreserved() {
        String compact = "{\"text\":\"{ not a json }\", \"list\":[\"a,b\",\"c:d\"]}";
        String expected =
                "{\n" +
                "  \"text\":\"{ not a json }\",\n" +
                "  \"list\":[\n" +
                "    \"a,b\",\n" +
                "    \"c:d\"\n" +
                "  ]\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }
}
