package com.cedarsoftware.io.prettyprint;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinterTest {

    /* ----------------------------------------------------------------------
     * List of public methods in JsonPrettyPrinter
     * ---------------------------------------------------------------------- */
    // public static String prettyPrint(String json)

    /* ----------------------------------------------------------------------
     * Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testPrettyPrint_NullInput_ReturnsNull() {
        assertNull(JsonPrettyPrinter.prettyPrint(null));
    }

    @Test
    public void testPrettyPrint_EmptyString_ReturnsEmpty() {
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));
    }

    @Test
    public void testPrettyPrint_WhitespaceOnly_ReturnsEmptyString() {
        assertEquals("", JsonPrettyPrinter.prettyPrint("   \t\n  "));
    }

    @Test
    public void testPrettyPrint_PrimitiveNull_ReturnsSameString() {
        assertEquals("null", JsonPrettyPrinter.prettyPrint("null"));
    }

    @Test
    public void testPrettyPrint_PrimitiveBoolean_ReturnsSameString() {
        assertEquals("true", JsonPrettyPrinter.prettyPrint("true"));
        assertEquals("false", JsonPrettyPrinter.prettyPrint("false"));
    }

    @Test
    public void testPrettyPrint_PrimitiveNumber_ReturnsSameString() {
        assertEquals("123", JsonPrettyPrinter.prettyPrint("123"));
        assertEquals("-45.67", JsonPrettyPrinter.prettyPrint("-45.67"));
        assertEquals("6.022e23", JsonPrettyPrinter.prettyPrint("6.022e23"));
    }

    @Test
    public void testPrettyPrint_PrimitiveString_ReturnsSameString() {
        assertEquals("\"hello world\"", JsonPrettyPrinter.prettyPrint("\"hello world\""));
        assertEquals("\"\"", JsonPrettyPrinter.prettyPrint("\"\""));
    }

    @Test
    public void testPrettyPrint_SimpleObject() {
        String input = "{\"a\":1,\"b\":2}";
        String expected = "{\n" +
                          "  \"a\":1,\n" +
                          "  \"b\":2\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_EmptyObject() {
        String input = "{}";
        String expected = "{}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_ArrayWithNestedObjects() {
        String input = "[{\"a\":1},{\"b\":2}]";
        String expected = "[\n" +
                          "  {\n" +
                          "    \"a\":1\n" +
                          "  },\n" +
                          "  {\n" +
                          "    \"b\":2\n" +
                          "  }\n" +
                          "]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_EmptyArray() {
        String input = "[]";
        String expected = "[]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_ObjectWithWhitespaceAndNewlines() {
        String input = "{ \"a\" : 1 , \"b\" : [ 2 , 3 ] }";
        String expected = "{\n" +
                          "  \"a\":1,\n" +
                          "  \"b\":[\n" +
                          "    2,\n" +
                          "    3\n" +
                          "  ]\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_StringContainingEscapedQuotesAndBraces() {
        // The whole JSON is a string primitive, so it must be returned unchanged (trimmed)
        String input = "\"{\\\"key\\\": \\\"value\\\"}\"";
        String expected = "\"{\\\"key\\\": \\\"value\\\"}\"";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_StringWithEscapedBackslashes() {
        String input = "\"C:\\\\Program Files\\\\App\"";
        String expected = "\"C:\\\\Program Files\\\\App\"";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    /* ----------------------------------------------------------------------
     * Edge‑case tests that exercise the internal helper logic via prettyPrint
     * ---------------------------------------------------------------------- */

    @Test
    public void testPrettyPrint_NestedArraysAndObjects() {
        String input = "{\"outer\":[{\"inner\":[]}, {\"inner\":{}}]}";
        String expected = "{\n" +
                          "  \"outer\":[\n" +
                          "    {\n" +
                          "      \"inner\":[]\n" +
                          "    },\n" +
                          "    {\n" +
                          "      \"inner\":{}\n" +
                          "    }\n" +
                          "  ]\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_CommaBeforeClosingBracket_NoExtraNewline() {
        // Verify that a comma directly before a closing bracket does not cause an extra newline
        String input = "[1,2,3]";
        String expected = "[\n" +
                          "  1,\n" +
                          "  2,\n" +
                          "  3\n" +
                          "]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_OpeningBraceImmediatelyClosed() {
        // Edge case where '{' is directly followed by '}' (empty object) – no newline should be inserted
        String input = "{\"empty\":{}}";
        String expected = "{\n" +
                          "  \"empty\":{}\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_EscapedCharactersInsideStringDoNotAffectIndentation() {
        // The string contains characters that look like JSON structural symbols but are escaped.
        String input = "{\"text\":\"Line1\\nLine2\\t{\\\"key\\\":\\\"value\\\"}\"}";
        String expected = "{\n" +
                          "  \"text\":\"Line1\\nLine2\\t{\\\"key\\\":\\\"value\\\"}\"\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }
}
