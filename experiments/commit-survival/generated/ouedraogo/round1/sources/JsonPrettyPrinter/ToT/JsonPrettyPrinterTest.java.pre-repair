package com.cedarsoftware.io.prettyprint;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link JsonPrettyPrinter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Null, empty and whitespace‑only inputs</li>
 *   <li>All primitive JSON values (null, boolean, number, string) with and without surrounding whitespace</li>
 *   <li>Empty objects and arrays</li>
 *   <li>Simple objects and arrays (indentation, new‑lines, commas)</li>
 *   <li>Nested structures (objects inside arrays, arrays inside objects)</li>
 *   <li>Escaped characters inside JSON strings (quotes, backslashes)</li>
 *   <li>Comma handling when the next non‑whitespace character is a closing brace/bracket</li>
 * </ul>
 */
public class JsonPrettyPrinterTest {

    /* -------------------------------------------------
     *  Basic null / empty handling
     * ------------------------------------------------- */

    @Test
    public void testNullInput() {
        assertNull(JsonPrettyPrinter.prettyPrint(null));
    }

    @Test
    public void testEmptyString() {
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));
    }

    @Test
    public void testWhitespaceOnlyString() {
        assertEquals("", JsonPrettyPrinter.prettyPrint("   \t\n  "));
    }

    /* -------------------------------------------------
     *  Primitive values
     * ------------------------------------------------- */

    @Test
    public void testPrimitiveNull() {
        assertEquals("null", JsonPrettyPrinter.prettyPrint("null"));
    }

    @Test
    public void testPrimitiveBooleanTrue() {
        assertEquals("true", JsonPrettyPrinter.prettyPrint("true"));
    }

    @Test
    public void testPrimitiveBooleanFalse() {
        assertEquals("false", JsonPrettyPrinter.prettyPrint("false"));
    }

    @Test
    public void testPrimitiveNumberInteger() {
        assertEquals("42", JsonPrettyPrinter.prettyPrint("42"));
    }

    @Test
    public void testPrimitiveNumberNegativeDecimal() {
        assertEquals("-3.14", JsonPrettyPrinter.prettyPrint("-3.14"));
    }

    @Test
    public void testPrimitiveNumberScientific() {
        assertEquals("6.022e23", JsonPrettyPrinter.prettyPrint("6.022e23"));
    }

    @Test
    public void testPrimitiveString() {
        assertEquals("\"hello\"", JsonPrettyPrinter.prettyPrint("\"hello\""));
    }

    @Test
    public void testPrimitiveStringWithWhitespace() {
        assertEquals("\"trimmed\"", JsonPrettyPrinter.prettyPrint("   \"trimmed\"   "));
    }

    /* -------------------------------------------------
     *  Empty containers
     * ------------------------------------------------- */

    @Test
    public void testEmptyObject() {
        assertEquals("{}", JsonPrettyPrinter.prettyPrint("{}"));
    }

    @Test
    public void testEmptyArray() {
        assertEquals("[]", JsonPrettyPrinter.prettyPrint("[]"));
    }

    /* -------------------------------------------------
     *  Simple objects / arrays
     * ------------------------------------------------- */

    @Test
    public void testSimpleObject() {
        String input = "{\"a\":1,\"b\":2}";
        String expected = "{\n" +
                          "  \"a\":1,\n" +
                          "  \"b\":2\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testSimpleArray() {
        String input = "[1,2,3]";
        String expected = "[\n" +
                          "  1,\n" +
                          "  2,\n" +
                          "  3\n" +
                          "]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    /* -------------------------------------------------
     *  Nested structures
     * ------------------------------------------------- */

    @Test
    public void testNestedObjectArray() {
        String input = "{\"numbers\":[1,2,3],\"inner\":{\"flag\":true}}";
        String expected = "{\n" +
                          "  \"numbers\":[\n" +
                          "    1,\n" +
                          "    2,\n" +
                          "    3\n" +
                          "  ],\n" +
                          "  \"inner\":{\n" +
                          "    \"flag\":true\n" +
                          "  }\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testArrayOfObjects() {
        String input = "[{\"id\":1},{\"id\":2}]";
        String expected = "[\n" +
                          "  {\n" +
                          "    \"id\":1\n" +
                          "  },\n" +
                          "  {\n" +
                          "    \"id\":2\n" +
                          "  }\n" +
                          "]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    /* -------------------------------------------------
     *  Escaped characters inside strings
     * ------------------------------------------------- */

    @Test
    public void testEscapedQuotesInString() {
        String input = "{\"text\":\"He said \\\"Hello\\\"\"}";
        String expected = "{\n" +
                          "  \"text\":\"He said \\\"Hello\\\"\"\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testEscapedBackslashesInString() {
        String input = "{\"path\":\"C:\\\\temp\\\\file.txt\"}";
        String expected = "{\n" +
                          "  \"path\":\"C:\\\\temp\\\\file.txt\"\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    /* -------------------------------------------------
     *  Comma before a closing brace/bracket (no extra newline)
     * ------------------------------------------------- */

    @Test
    public void testCommaBeforeClosingBracketNoNewline() {
        // The comma is directly before the closing bracket; the printer must NOT add a newline after it.
        String input = "[1,]";
        String expected = "[\n" +
                          "  1,\n" +
                          "]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testCommaBeforeClosingBraceNoNewline() {
        // Same idea for an object.
        String input = "{\"a\":1,}";
        String expected = "{\n" +
                          "  \"a\":1,\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    /* -------------------------------------------------
     *  Complex whitespace handling inside the input
     * ------------------------------------------------- */

    @Test
    public void testCompactJsonWithIrregularWhitespace() {
        String input = " { \"x\" : [ 10 , {\"y\":null} ] } ";
        String expected = "{\n" +
                          "  \"x\":[\n" +
                          "    10,\n" +
                          "    {\n" +
                          "      \"y\":null\n" +
                          "    }\n" +
                          "  ]\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }
}
