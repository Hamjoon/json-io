package com.cedarsoftware.io.prettyprint;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinterTest {

    /* --------------------------------------------------------------------- *
     *  Primitive handling tests
     * --------------------------------------------------------------------- */

    @Test
    public void testPrettyPrint_NullInput_ReturnsNull() {
        assertNull(JsonPrettyPrinter.prettyPrint(null));
    }

    @Test
    public void testPrettyPrint_EmptyString_ReturnsEmpty() {
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));
    }

    @Test
    public void testPrettyPrint_PrimitiveNumber() {
        String input = "  12345  ";
        String expected = "12345";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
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
        String input = "\"simple string\"";
        assertEquals("\"simple string\"", JsonPrettyPrinter.prettyPrint(input));
    }

    /* --------------------------------------------------------------------- *
     *  Simple JSON structures
     * --------------------------------------------------------------------- */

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
        assertEquals("{}", JsonPrettyPrinter.prettyPrint("{}"));
    }

    @Test
    public void testPrettyPrint_EmptyArray() {
        assertEquals("[]", JsonPrettyPrinter.prettyPrint("[]"));
    }

    @Test
    public void testPrettyPrint_ArrayOfPrimitives() {
        String input = "[1,2,3]";
        String expected = "[\n" +
                "  1,\n" +
                "  2,\n" +
                "  3\n" +
                "]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    /* --------------------------------------------------------------------- *
     *  Nested structures and indentation correctness
     * --------------------------------------------------------------------- */

    @Test
    public void testPrettyPrint_NestedObjectAndArray() {
        String input = "{\"obj\":{\"inner\":[1,2,3]},\"emptyArray\":[]}";
        String expected = "{\n" +
                "  \"obj\": {\n" +
                "    \"inner\": [\n" +
                "      1,\n" +
                "      2,\n" +
                "      3\n" +
                "    ]\n" +
                "  },\n" +
                "  \"emptyArray\": []\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_ObjectWithStringContainingBraces() {
        String input = "{\"msg\":\"{ not a brace }\"}";
        String expected = "{\n" +
                "  \"msg\":\"{ not a brace }\"\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_StringWithEscapedQuotesAndBackslashes() {
        String input = "{\"text\":\"He said \\\"Hello\\\" and backslash \\\\\\\\ test\"}";
        String expected = "{\n" +
                "  \"text\":\"He said \\\"Hello\\\" and backslash \\\\\\\\ test\"\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_ObjectWithWhitespaceAndNewlines() {
        String input = "  { \"a\" : 1 , \"b\" : [ true , false ] }  ";
        String expected = "{\n" +
                "  \"a\":1,\n" +
                "  \"b\": [\n" +
                "    true,\n" +
                "    false\n" +
                "  ]\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    /* --------------------------------------------------------------------- *
     *  Edge cases for the internal helper logic (indirectly via prettyPrint)
     * --------------------------------------------------------------------- */

    @Test
    public void testPrettyPrint_ClosingImmediatelyAfterOpeningObject() {
        // This exercises isNextCharClosing and isPrevCharOpening for '{}'
        assertEquals("{}", JsonPrettyPrinter.prettyPrint("{ }"));
    }

    @Test
    public void testPrettyPrint_ClosingImmediatelyAfterOpeningArray() {
        // This exercises isNextCharClosing and isPrevCharOpening for '[]'
        assertEquals("[]", JsonPrettyPrinter.prettyPrint("[ ]"));
    }

    @Test
    public void testPrettyPrint_MixedEscapedAndLiteralQuotes() {
        // Ensure escaped quotes do not toggle the inString flag
        String input = "{\"a\":\"value with \\\"escaped\\\" quotes\"}";
        String expected = "{\n" +
                "  \"a\":\"value with \\\"escaped\\\" quotes\"\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }
}
