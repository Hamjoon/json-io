package com.cedarsoftware.io.prettyprint;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonPrettyPrinterTest {

    /*** 1. Basic functionality – simple object with two fields ***/
    @Test
    public void testPrettyPrintSimpleObject() {
        String compact = "{\"a\":1,\"b\":2}";
        String expected = "{\n" +
                          "  \"a\":1,\n" +
                          "  \"b\":2\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    /*** 2. Null input should be returned unchanged ***/
    @Test
    public void testPrettyPrintNullInput() {
        assertNull(JsonPrettyPrinter.prettyPrint(null));
    }

    /*** 3. Empty string input should be returned unchanged ***/
    @Test
    public void testPrettyPrintEmptyString() {
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));
    }

    /*** 4. Whitespace‑only input should be trimmed and returned unchanged ***/
    @Test
    public void testPrettyPrintWhitespaceOnly() {
        String input = "   \n\t  ";
        assertEquals("", JsonPrettyPrinter.prettyPrint(input));
    }

    /*** 5. Primitive values – null, boolean, number, and string ***/
    @Test
    public void testPrettyPrintPrimitives() {
        assertEquals("null", JsonPrettyPrinter.prettyPrint("null"));
        assertEquals("true", JsonPrettyPrinter.prettyPrint("true"));
        assertEquals("false", JsonPrettyPrinter.prettyPrint("false"));
        assertEquals("12345", JsonPrettyPrinter.prettyPrint("12345"));
        assertEquals("-12.34e+5", JsonPrettyPrinter.prettyPrint("-12.34e+5"));
        assertEquals("\"hello world\"", JsonPrettyPrinter.prettyPrint("\"hello world\""));
    }

    /*** 6. Empty object and empty array ***/
    @Test
    public void testPrettyPrintEmptyStructures() {
        assertEquals("{}", JsonPrettyPrinter.prettyPrint("{}"));
        assertEquals("[]", JsonPrettyPrinter.prettyPrint("[]"));
    }

    /*** 7. Nested objects and arrays – verify indentation depth ***/
    @Test
    public void testPrettyPrintNestedStructures() {
        String compact = "{\"outer\":{\"inner\":[1,2,{\"x\":null}]}}";
        String expected = "{\n" +
                          "  \"outer\":{\n" +
                          "    \"inner\":[\n" +
                          "      1,\n" +
                          "      2,\n" +
                          "      {\n" +
                          "        \"x\":null\n" +
                          "      }\n" +
                          "    ]\n" +
                          "  }\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    /*** 8. Strings containing escaped quotes and backslashes – should stay untouched ***/
    @Test
    public void testPrettyPrintEscapedCharactersInString() {
        String compact = "{\"msg\":\"He said \\\"Hello\\\" and left \\\\\""}";
        // The expected output keeps the escaped characters exactly as they appear.
        String expected = "{\n" +
                          "  \"msg\":\"He said \\\"Hello\\\" and left \\\\\\\"\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    /*** 9. Commas and colons inside string literals – must not affect formatting ***/
    @Test
    public void testPrettyPrintCommasAndColonsInsideString() {
        String compact = "{\"data\":\"a,b:c\"}";
        String expected = "{\n" +
                          "  \"data\":\"a,b:c\"\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    /*** 10. Verify that indentation uses exactly two spaces per level ***/
    @Test
    public void testIndentationSize() {
        String compact = "[{\"a\":1},{\"b\":2}]";
        String pretty = JsonPrettyPrinter.prettyPrint(compact);
        // Count spaces before a known nested key
        String[] lines = pretty.split("\n");
        // line 2 should be "  {"
        assertThat(lines[1], startsWith("  {"));
        // line 3 should be "    \"a\":1"
        assertThat(lines[2], startsWith("    \"a\":1"));
    }

    /*** 11. Complex mix: array of objects with empty inner structures ***/
    @Test
    public void testPrettyPrintComplexMix() {
        String compact = "[{},[{\"x\":[]}] ]";
        String expected = "[\n" +
                          "  {},\n" +
                          "  [\n" +
                          "    {\n" +
                          "      \"x\":[]\n" +
                          "    }\n" +
                          "  ]\n" +
                          "]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    /*** 12. Input already pretty‑printed – should remain unchanged apart from trimming ***/
    @Test
    public void testPrettyPrintAlreadyPretty() {
        String pretty = "{\n" +
                        "  \"a\": 1,\n" +
                        "  \"b\": [\n" +
                        "    2,\n" +
                        "    3\n" +
                        "  ]\n" +
                        "}";
        // The method will remove spaces that are not inside strings but keep the overall layout.
        String result = JsonPrettyPrinter.prettyPrint(pretty);
        // The expected result is the same layout but without the spaces after ':' (the implementation does not add a space).
        String expected = "{\n" +
                          "  \"a\":1,\n" +
                          "  \"b\":[\n" +
                          "    2,\n" +
                          "    3\n" +
                          "  ]\n" +
                          "}";
        assertEquals(expected, result);
    }

    /*** 13. Verify that a closing brace directly follows an opening brace produces no extra newline ***/
    @Test
    public void testEmptyObjectInsideArrayNoExtraNewline() {
        String compact = "[{}]";
        String expected = "[\n" +
                          "  {}\n" +
                          "]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    /*** 14. Verify that a closing bracket directly follows an opening bracket produces no extra newline ***/
    @Test
    public void testEmptyArrayInsideObjectNoExtraNewline() {
        String compact = "{\"list\":[]}";
        String expected = "{\n" +
                          "  \"list\":[]\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }
}
