package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinterTest {

    // -----------------------------------------------------------------
    // Primitive handling
    // -----------------------------------------------------------------
    @Test
    public void testPrettyPrintNullPrimitive() {
        assertEquals("null", JsonPrettyPrinter.prettyPrint("null"));
    }

    @Test
    public void testPrettyPrintBooleanPrimitives() {
        assertEquals("true", JsonPrettyPrinter.prettyPrint("true"));
        assertEquals("false", JsonPrettyPrinter.prettyPrint("false"));
    }

    @Test
    public void testPrettyPrintNumberPrimitives() {
        assertEquals("123", JsonPrettyPrinter.prettyPrint("123"));
        assertEquals("-45.6", JsonPrettyPrinter.prettyPrint("-45.6"));
        assertEquals("3.14e10", JsonPrettyPrinter.prettyPrint("3.14e10"));
    }

    @Test
    public void testPrettyPrintStringPrimitive() {
        assertEquals("\"hello\"", JsonPrettyPrinter.prettyPrint("\"hello\""));
        // String with escaped quotes
        assertEquals("\"He said \\\"Hello\\\"\"", JsonPrettyPrinter.prettyPrint("\"He said \\\"Hello\\\"\""));
    }

    @Test
    public void testPrettyPrintEmptyOrNullInput() {
        assertNull(JsonPrettyPrinter.prettyPrint(null));
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));
        // Input consisting only of whitespace becomes empty after trim
        assertEquals("", JsonPrettyPrinter.prettyPrint("   \n\t  "));
    }

    // -----------------------------------------------------------------
    // Empty collections
    // -----------------------------------------------------------------
    @Test
    public void testEmptyObjectAndArray() {
        assertEquals("{}", JsonPrettyPrinter.prettyPrint("{}"));
        assertEquals("[]", JsonPrettyPrinter.prettyPrint("[]"));
    }

    // -----------------------------------------------------------------
    // Simple object with primitives
    // -----------------------------------------------------------------
    @Test
    public void testSimpleObjectFormatting() {
        String input = "{\"a\":1,\"b\":true,\"c\":\"text\"}";
        String expected =
                "{\n" +
                "  \"a\":1,\n" +
                "  \"b\":true,\n" +
                "  \"c\":\"text\"\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    // -----------------------------------------------------------------
    // Nested object/array formatting
    // -----------------------------------------------------------------
    @Test
    public void testNestedStructureFormatting() {
        String input = "{\"a\":1,\"b\":[2,3],\"c\":{\"d\":\"e\"}}";
        String expected =
                "{\n" +
                "  \"a\":1,\n" +
                "  \"b\":[\n" +
                "    2,\n" +
                "    3\n" +
                "  ],\n" +
                "  \"c\":{\n" +
                "    \"d\":\"e\"\n" +
                "  }\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    // -----------------------------------------------------------------
    // Array of objects
    // -----------------------------------------------------------------
    @Test
    public void testArrayOfObjectsFormatting() {
        String input = "[{\"x\":10},{\"y\":20}]";
        String expected =
                "[\n" +
                "  {\n" +
                "    \"x\":10\n" +
                "  },\n" +
                "  {\n" +
                "    \"y\":20\n" +
                "  }\n" +
                "]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    // -----------------------------------------------------------------
    // Strings containing JSON control characters
    // -----------------------------------------------------------------
    @Test
    public void testStringWithEscapedBracesAndBrackets() {
        String input = "{\"s\":\"[ { \\\"inner\\\": \\\"value\\\" } ]\"}";
        String expected =
                "{\n" +
                "  \"s\":\"[ { \\\"inner\\\": \\\"value\\\" } ]\"\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    // -----------------------------------------------------------------
    // Handling of whitespace in the input
    // -----------------------------------------------------------------
    @Test
    public void testInputWithIrregularWhitespace() {
        String input = " { \"a\" : 1 , \"b\" : [ 2 , 3 ] , \"c\" : { \"d\" : \"e\" } } ";
        String expected =
                "{\n" +
                "  \"a\":1,\n" +
                "  \"b\":[\n" +
                "    2,\n" +
                "    3\n" +
                "  ],\n" +
                "  \"c\":{\n" +
                "    \"d\":\"e\"\n" +
                "  }\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    // -----------------------------------------------------------------
    // Complex string with escaped backslashes and quotes
    // -----------------------------------------------------------------
    @Test
    public void testComplexEscapedStringInsideObject() {
        String input = "{\"path\":\"C:\\\\Program Files\\\\App\",\"msg\":\"Line1\\nLine2\"}";
        String expected =
                "{\n" +
                "  \"path\":\"C:\\\\Program Files\\\\App\",\n" +
                "  \"msg\":\"Line1\\nLine2\"\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    // -----------------------------------------------------------------
    // Verify that commas before a closing bracket do not add an extra newline
    // -----------------------------------------------------------------
    @Test
    public void testCommaBeforeClosingBracket() {
        String input = "[1,2,3]";
        String expected =
                "[\n" +
                "  1,\n" +
                "  2,\n" +
                "  3\n" +
                "]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    // -----------------------------------------------------------------
    // Verify that empty nested structures are handled correctly
    // -----------------------------------------------------------------
    @Test
    public void testEmptyNestedStructures() {
        String input = "{\"emptyObj\":{},\"emptyArr\":[]}";
        String expected =
                "{\n" +
                "  \"emptyObj\":{},\n" +
                "  \"emptyArr\":[]\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    // -----------------------------------------------------------------
    // Verify that a colon is not followed by a space (as per implementation comment)
    // -----------------------------------------------------------------
    @Test
    public void testColonSpacing() {
        String input = "{\"k\":\"v\"}";
        String expected =
                "{\n" +
                "  \"k\":\"v\"\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }
}
