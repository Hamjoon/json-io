package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinterTest {

    /* ----------------------------------------------------------------------
     *  Public method list
     * ---------------------------------------------------------------------- */
    // public static String prettyPrint(String json)

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testPrettyPrint_NullInput() {
        assertNull(JsonPrettyPrinter.prettyPrint(null));
    }

    @Test
    public void testPrettyPrint_EmptyString() {
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));
    }

    @Test
    public void testPrettyPrint_WhitespaceOnly() {
        assertEquals("", JsonPrettyPrinter.prettyPrint("   \t  \n"));
    }

    @Test
    public void testPrettyPrint_PrimitiveNumber() {
        assertEquals("12345", JsonPrettyPrinter.prettyPrint("12345"));
    }

    @Test
    public void testPrettyPrint_PrimitiveNumberWithSpaces() {
        assertEquals("123", JsonPrettyPrinter.prettyPrint("  123  "));
    }

    @Test
    public void testPrettyPrint_PrimitiveBooleanTrue() {
        assertEquals("true", JsonPrettyPrinter.prettyPrint("true"));
    }

    @Test
    public void testPrettyPrint_PrimitiveBooleanFalse() {
        assertEquals("false", JsonPrettyPrinter.prettyPrint("false"));
    }

    @Test
    public void testPrettyPrint_PrimitiveNull() {
        assertEquals("null", JsonPrettyPrinter.prettyPrint("null"));
    }

    @Test
    public void testPrettyPrint_PrimitiveString() {
        assertEquals("\"hello\"", JsonPrettyPrinter.prettyPrint("\"hello\""));
    }

    @Test
    public void testPrettyPrint_StringWithEscapedQuote() {
        String input = "\"He\\\"llo\"";
        assertEquals(input, JsonPrettyPrinter.prettyPrint(input));
    }

    /* ----------------------------------------------------------------------
     *  Structure / indentation tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testPrettyPrint_SimpleObject() {
        String compact = "{\"a\":1,\"b\":2}";
        String expected =
                "{\n" +
                "  \"a\":1,\n" +
                "  \"b\":2\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void testPrettyPrint_NestedObjectAndArray() {
        String compact = "{\"person\":{\"name\":\"John\",\"age\":30,\"phones\":[\"123\",\"456\"]},\"active\":true}";
        String expected =
                "{\n" +
                "  \"person\":{\n" +
                "    \"name\":\"John\",\n" +
                "    \"age\":30,\n" +
                "    \"phones\":[\n" +
                "      \"123\",\n" +
                "      \"456\"\n" +
                "    ]\n" +
                "  },\n" +
                "  \"active\":true\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void testPrettyPrint_Array() {
        String compact = "[1,2,3]";
        String expected =
                "[\n" +
                "  1,\n" +
                "  2,\n" +
                "  3\n" +
                "]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void testPrettyPrint_EmptyObject() {
        assertEquals("{}", JsonPrettyPrinter.prettyPrint("{}"));
    }

    @Test
    public void testPrettyPrint_EmptyArray() {
        assertEquals("[]", JsonPrettyPrinter.prettyPrint("[]"));
    }

    @Test
    public void testPrettyPrint_ObjectWithEmptyArray() {
        String compact = "{\"list\":[]}";
        String expected =
                "{\n" +
                "  \"list\":[]\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void testPrettyPrint_ObjectWithEmptyObject() {
        String compact = "{\"inner\":{}}";
        String expected =
                "{\n" +
                "  \"inner\":{}\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case / special‑character tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testPrettyPrint_StringContainingBraces() {
        String compact = "{\"text\":\"{ not a brace }\"}";
        String expected =
                "{\n" +
                "  \"text\":\"{ not a brace }\"\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void testPrettyPrint_EscapedBackslashInString() {
        String compact = "{\"path\":\"C\\\\\\temp\"}";
        String expected =
                "{\n" +
                "  \"path\":\"C\\\\\\temp\"\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void testPrettyPrint_StringWithUnicodeEscapes() {
        String compact = "{\"unicode\":\"\\u00A9\"}";
        String expected =
                "{\n" +
                "  \"unicode\":\"\\u00A9\"\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void testPrettyPrint_MixedWhitespaceAndNewlines() {
        String compact = " { \"a\" : 1 , \"b\" : [ 2 , 3 ] } ";
        String expected =
                "{\n" +
                "  \"a\":1,\n" +
                "  \"b\":[\n" +
                "    2,\n" +
                "    3\n" +
                "  ]\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    /* ----------------------------------------------------------------------
     *  Verification that internal helper methods are exercised via public API
     * ---------------------------------------------------------------------- */

    @Test
    public void testPrettyPrint_NumberEdgeCases() {
        // Large number, negative, scientific notation – all should be treated as primitives
        assertEquals("12345678901234567890", JsonPrettyPrinter.prettyPrint("12345678901234567890"));
        assertEquals("-42", JsonPrettyPrinter.prettyPrint("-42"));
        assertEquals("6.022e23", JsonPrettyPrinter.prettyPrint("6.022e23"));
    }

    @Test
    public void testPrettyPrint_BooleanEdgeCases() {
        // Upper‑case variants are not JSON booleans, should be treated as strings
        String input = "\"TRUE\"";
        assertEquals(input, JsonPrettyPrinter.prettyPrint(input));
    }
}
