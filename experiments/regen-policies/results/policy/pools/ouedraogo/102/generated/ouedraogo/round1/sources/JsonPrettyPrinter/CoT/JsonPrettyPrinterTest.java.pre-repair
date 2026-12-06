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
    public void testPrettyPrint_WhitespaceOnly_Trimmed() {
        assertEquals("", JsonPrettyPrinter.prettyPrint("   \n\t  "));
    }

    @Test
    public void testPrettyPrint_PrimitiveNumber() {
        assertEquals("12345", JsonPrettyPrinter.prettyPrint("12345"));
        assertEquals("-12.34", JsonPrettyPrinter.prettyPrint("-12.34"));
    }

    @Test
    public void testPrettyPrint_PrimitiveBoolean() {
        assertEquals("true", JsonPrettyPrinter.prettyPrint("true"));
        assertEquals("false", JsonPrettyPrinter.prettyPrint("false"));
    }

    @Test
    public void testPrettyPrint_PrimitiveNull() {
        assertEquals("null", JsonPrettyPrinter.prettyPrint("null"));
    }

    @Test
    public void testPrettyPrint_PrimitiveString() {
        assertEquals("\"hello world\"", JsonPrettyPrinter.prettyPrint("\"hello world\""));
    }

    @Test
    public void testPrettyPrint_SimpleObject() {
        String compact = "{\"a\":1,\"b\":2}";
        String expected = "{\n" +
                          "  \"a\":1,\n" +
                          "  \"b\":2\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void testPrettyPrint_EmptyObjectAndArray() {
        assertEquals("{}", JsonPrettyPrinter.prettyPrint("{}"));
        assertEquals("[]", JsonPrettyPrinter.prettyPrint("[]"));
    }

    @Test
    public void testPrettyPrint_NestedObjectAndArray() {
        String compact = "{\"obj\":{\"x\":10},\"arr\":[1,2,3]}";
        String expected = "{\n" +
                          "  \"obj\":{\n" +
                          "    \"x\":10\n" +
                          "  },\n" +
                          "  \"arr\":[\n" +
                          "    1,\n" +
                          "    2,\n" +
                          "    3\n" +
                          "  ]\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void testPrettyPrint_StringWithEscapedQuotesAndBackslashes() {
        // JSON string: "\"hello\\\"world\""
        String json = "\"hello\\\"world\"";
        assertEquals(json, JsonPrettyPrinter.prettyPrint(json));
    }

    @Test
    public void testPrettyPrint_StringContainingBracesAndBrackets() {
        String compact = "{\"key\":\"value{with}[brackets]\"}";
        String expected = "{\n" +
                          "  \"key\":\"value{with}[brackets]\"\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void testPrettyPrint_MalformedJsonDoesNotThrow() {
        // Not a valid JSON, but the method should not throw an exception.
        String malformed = "{unquoted:1, \"good\":true}";
        // We only assert that a non‑null string is returned and that it contains the original characters.
        String result = JsonPrettyPrinter.prettyPrint(malformed);
        assertNotNull(result);
        assertTrue(result.contains("unquoted"));
        assertTrue(result.contains("\"good\":true"));
    }

    /* ----------------------------------------------------------------------
     *  Edge case tests for internal helper behaviours (indirectly exercised)
     * ---------------------------------------------------------------------- */

    @Test
    public void testPrettyPrint_ArrayWithWhitespaceAndTrailingComma() {
        // Although trailing commas are not valid JSON, the printer should handle the characters gracefully.
        String compact = "[ 1 , 2 , 3 , ]";
        String expected = "[\n" +
                          "  1,\n" +
                          "  2,\n" +
                          "  3,\n" +
                          "  \n" + // the trailing comma leads to an empty element before the closing bracket
                          "]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void testPrettyPrint_ObjectWithMixedWhitespace() {
        String compact = "{ \"a\" : 1 ,\"b\": [  ] , \"c\" : { } }";
        String expected = "{\n" +
                          "  \"a\":1,\n" +
                          "  \"b\":[\n" +
                          "  ],\n" +
                          "  \"c\":{}\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }
}
