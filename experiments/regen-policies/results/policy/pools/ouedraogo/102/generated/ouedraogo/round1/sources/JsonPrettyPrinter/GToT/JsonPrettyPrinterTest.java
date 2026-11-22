package com.cedarsoftware.io.prettyprint;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonPrettyPrinterTest {

    /* ----------------------------------------------------------------------
     *  Public method under test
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
    public void testPrettyPrint_WhitespaceOnly_ReturnsTrimmedEmpty() {
        assertEquals("", JsonPrettyPrinter.prettyPrint("   \t\n  "));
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
        assertEquals("\"hello\"", JsonPrettyPrinter.prettyPrint("\"hello\""));
    }

    @Test
    public void testPrettyPrint_EmptyObject() {
        String input = "{}";
        String expected = "{}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_EmptyArray() {
        String input = "[]";
        String expected = "[]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_SimpleObject() {
        String input = "{\"a\":1}";
        String expected = "{\n" +
                          "  \"a\":1\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_ObjectWithMultipleFields() {
        String input = "{\"a\":1,\"b\":2,\"c\":3}";
        String expected = "{\n" +
                          "  \"a\":1,\n" +
                          "  \"b\":2,\n" +
                          "  \"c\":3\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_ObjectContainingArray() {
        String input = "{\"arr\":[1,2,3]}";
        String expected = "{\n" +
                          "  \"arr\":[\n" +
                          "    1,\n" +
                          "    2,\n" +
                          "    3\n" +
                          "  ]\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_NestedObjectsAndArrays() {
        String input = "{\"obj\":{\"inner\":[{\"x\":true},false]},\"num\":42}";
        String expected = "{\n" +
                          "  \"obj\":{\n" +
                          "    \"inner\":[\n" +
                          "      {\n" +
                          "        \"x\":true\n" +
                          "      },\n" +
                          "      false\n" +
                          "    ]\n" +
                          "  },\n" +
                          "  \"num\":42\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_StringWithEscapedCharacters() {
        String input = "{\"text\":\"He said, \\\"Hello\\\" and left.\"}";
        String expected = "{\n" +
                          "  \"text\":\"He said, \\\"Hello\\\" and left.\"\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_ArrayOfObjects() {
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
    public void testPrettyPrint_ComplexMixedStructure() {
        String input = "{\"menu\":{ \"id\": \"file\", \"value\": \"File\", \"popup\": { \"menuitem\": [ {\"value\": \"New\", \"onclick\": \"CreateNewDoc()\"}, {\"value\": \"Open\", \"onclick\": \"OpenDoc()\"}, {\"value\": \"Close\", \"onclick\": \"CloseDoc()\"} ] } } }";
        String expected = "{\n" +
                          "  \"menu\":{\n" +
                          "    \"id\":\"file\",\n" +
                          "    \"value\":\"File\",\n" +
                          "    \"popup\":{\n" +
                          "      \"menuitem\":[\n" +
                          "        {\n" +
                          "          \"value\":\"New\",\n" +
                          "          \"onclick\":\"CreateNewDoc()\"\n" +
                          "        },\n" +
                          "        {\n" +
                          "          \"value\":\"Open\",\n" +
                          "          \"onclick\":\"OpenDoc()\"\n" +
                          "        },\n" +
                          "        {\n" +
                          "          \"value\":\"Close\",\n" +
                          "          \"onclick\":\"CloseDoc()\"\n" +
                          "        }\n" +
                          "      ]\n" +
                          "    }\n" +
                          "  }\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case tests that target internal helper logic
     * ---------------------------------------------------------------------- */

    @Test
    public void testPrettyPrint_WhitespaceAroundRoot() {
        String input = "   {\"a\":1}   ";
        String expected = "{\n" +
                          "  \"a\":1\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_CommaBeforeClosingBrace_NoExtraNewline() {
        // The comma after the last element should not happen in valid JSON,
        // but we verify the printer does not insert an extra newline before '}'
        String input = "{\"a\":1,}";
        String expected = "{\n" +
                          "  \"a\":1,\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_BracketsInsideStringAreIgnored() {
        String input = "{\"s\":\"[not a bracket]\", \"a\":[1,2]}";
        String expected = "{\n" +
                          "  \"s\":\"[not a bracket]\",\n" +
                          "  \"a\":[\n" +
                          "    1,\n" +
                          "    2\n" +
                          "  ]\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_EscapedBackslashAndQuoteInsideString() {
        String input = "{\"path\":\"C:\\\\Program Files\\\\App\",\"quote\":\"She said, \\\"Hi!\\\"\"}";
        String expected = "{\n" +
                          "  \"path\":\"C:\\\\Program Files\\\\App\",\n" +
                          "  \"quote\":\"She said, \\\"Hi!\\\"\"\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    public void testPrettyPrint_NumberParsingEdgeCases() {
        // Numbers that can be parsed by Double.parseDouble but are not typical JSON numbers
        String input = "1e10";
        assertEquals("1e10", JsonPrettyPrinter.prettyPrint(input));

        // Invalid number – should be treated as a non‑primitive and cause normal object processing
        String complex = "{\"num\":1e10}";
        String expected = "{\n" +
                          "  \"num\":1e10\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(complex));
    }

    @Test
    public void testPrettyPrint_MultiLineStringLiteral() {
        // JSON strings cannot contain literal newlines, but escaped ones are allowed.
        String input = "{\"msg\":\"Line1\\nLine2\"}";
        String expected = "{\n" +
                          "  \"msg\":\"Line1\\nLine2\"\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    /* ----------------------------------------------------------------------
     *  Verification that prettyPrint does not modify already pretty JSON
     * ---------------------------------------------------------------------- */

    @Test
    public void testPrettyPrint_AlreadyPrettyJson_IsIdempotent() {
        String alreadyPretty = "{\n" +
                               "  \"a\":1,\n" +
                               "  \"b\":[\n" +
                               "    true,\n" +
                               "    false\n" +
                               "  ]\n" +
                               "}";
        assertEquals(alreadyPretty, JsonPrettyPrinter.prettyPrint(alreadyPretty));
    }
}
