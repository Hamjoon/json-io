package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonPrettyPrinterTest {

    /* ----------------------------------------------------------------------
     *  Public method signatures extracted from JsonPrettyPrinter
     * ---------------------------------------------------------------------- */
    // public static String prettyPrint(String json)

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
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
    public void testPrettyPrint_PrimitiveNumber_ReturnsTrimmedNumber() {
        assertEquals("12345", JsonPrettyPrinter.prettyPrint("  12345  "));
    }

    @Test
    public void testPrettyPrint_PrimitiveBoolean_ReturnsTrimmedBoolean() {
        assertEquals("true", JsonPrettyPrinter.prettyPrint("\ntrue\t"));
        assertEquals("false", JsonPrettyPrinter.prettyPrint(" false "));
    }

    @Test
    public void testPrettyPrint_PrimitiveNull_ReturnsTrimmedNull() {
        assertEquals("null", JsonPrettyPrinter.prettyPrint("  null "));
    }

    @Test
    public void testPrettyPrint_PrimitiveString_ReturnsTrimmedString() {
        assertEquals("\"hello\"", JsonPrettyPrinter.prettyPrint("   \"hello\"   "));
    }

    @Test
    public void testPrettyPrint_EmptyObject_ReturnsEmptyObject() {
        assertEquals("{}", JsonPrettyPrinter.prettyPrint("{}"));
        assertEquals("{}", JsonPrettyPrinter.prettyPrint("{ }"));
    }

    @Test
    public void testPrettyPrint_EmptyArray_ReturnsEmptyArray() {
        assertEquals("[]", JsonPrettyPrinter.prettyPrint("[]"));
        assertEquals("[]", JsonPrettyPrinter.prettyPrint("[   ]"));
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
    public void testPrettyPrint_SimpleArray() {
        String input = "[1,2,3]";
        String expected = "[\n" +
                          "  1,\n" +
                          "  2,\n" +
                          "  3\n" +
                          "]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_NestedObjectAndArray() {
        String input = "{\"obj\":{\"inner\":[1,2,3],\"empty\":{}},\"arr\":[{\"k\":\"v\"}]}";
        String expected = "{\n" +
                          "  \"obj\":{\n" +
                          "    \"inner\":[\n" +
                          "      1,\n" +
                          "      2,\n" +
                          "      3\n" +
                          "    ],\n" +
                          "    \"empty\":{}\n" +
                          "  },\n" +
                          "  \"arr\":[\n" +
                          "    {\n" +
                          "      \"k\":\"v\"\n" +
                          "    }\n" +
                          "  ]\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_StringWithEscapedQuotes() {
        String input = "{\"text\":\"He said \\\"Hello\\\"\"}";
        String expected = "{\n" +
                          "  \"text\":\"He said \\\"Hello\\\"\"\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_StringContainingBracketsAndBraces() {
        String input = "{\"s\":\"{[}]\"}";
        String expected = "{\n" +
                          "  \"s\":\"{[}]\"\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_ComplexWhitespaceAndNewlines() {
        String input = "  {  \"a\" : [ 1 , 2 , {\"b\":true} ] , \"c\" : null }  ";
        String expected = "{\n" +
                          "  \"a\":[\n" +
                          "    1,\n" +
                          "    2,\n" +
                          "    {\n" +
                          "      \"b\":true\n" +
                          "    }\n" +
                          "  ],\n" +
                          "  \"c\":null\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_MalformedJson_DoesNotThrowException() {
        // The printer does not validate JSON; it should simply process characters.
        String malformed = "{\"a\":1,,\"b\":2}";
        String result = JsonPrettyPrinter.prettyPrint(malformed);
        // Ensure the result is non‑null and contains the original characters in a pretty format.
        assertNotNull(result);
        assertTrue(result.contains("\"a\":1"));
        assertTrue(result.contains("\"b\":2"));
    }

    @Test
    public void testPrettyPrint_EscapedBackslashInsideString() {
        String input = "{\"path\":\"C\\\\\\temp\\\\file.txt\"}";
        String expected = "{\n" +
                          "  \"path\":\"C\\\\\\temp\\\\file.txt\"\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_NumberWithExponent() {
        // Numbers are treated as primitives and returned unchanged (after trim)
        assertEquals("1.23e4", JsonPrettyPrinter.prettyPrint("  1.23e4  "));
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case tests focusing on internal helper behaviour via public API
     * ---------------------------------------------------------------------- */

    @Test
    public void testPrettyPrint_ObjectWithImmediateClosingBrace() {
        // Tests the isNextCharClosing logic – no newline should be added after '{' when it is immediately closed.
        String input = "{\"empty\":{}}";
        String expected = "{\n" +
                          "  \"empty\":{}\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_ArrayWithImmediateClosingBracket() {
        // Tests the isNextCharClosing logic for arrays.
        String input = "[[]]";
        String expected = "[\n" +
                          "  []\n" +
                          "]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_MultipleCommasAndTrailingComma() {
        // Verify that a trailing comma does not cause an extra newline beyond the last element.
        String input = "[1,2,3,]";
        String expected = "[\n" +
                          "  1,\n" +
                          "  2,\n" +
                          "  3,\n" +
                          "]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }
}
