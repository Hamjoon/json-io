package com.cedarsoftware.io.prettyprint;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link JsonPrettyPrinter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Handling of {@code null} and empty inputs.</li>
 *   <li>Recognition of JSON primitives (null, boolean, number, string).</li>
 *   <li>Pretty‑printing of objects, arrays, nested structures and edge cases
 *       such as empty containers.</li>
 *   <li>Correct handling of escaped characters inside JSON strings.</li>
 *   <li>Verification that the implementation does not add unwanted spaces
 *       after colons.</li>
 * </ul>
 *
 * All assertions use only the public API of {@link JsonPrettyPrinter}
 * and standard JDK classes (no reflection, mocking or external libraries).
 */
public class JsonPrettyPrinterTest {

    /* -------------------------------------------------------------
     *  Tests for the public entry point: prettyPrint(String json)
     *  ------------------------------------------------------------- */

    @Test
    public void prettyPrint_NullInput_ReturnsNull() {
        assertNull(JsonPrettyPrinter.prettyPrint(null));
    }

    @Test
    public void prettyPrint_EmptyString_ReturnsEmptyString() {
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));
    }

    @Test
    public void prettyPrint_PrimitiveNumber_IsReturnedUnchanged() {
        assertEquals("12345", JsonPrettyPrinter.prettyPrint("12345"));
    }

    @Test
    public void prettyPrint_PrimitiveBoolean_IsReturnedUnchanged() {
        assertEquals("true", JsonPrettyPrinter.prettyPrint("true"));
        assertEquals("false", JsonPrettyPrinter.prettyPrint("false"));
    }

    @Test
    public void prettyPrint_PrimitiveNull_IsReturnedUnchanged() {
        assertEquals("null", JsonPrettyPrinter.prettyPrint("null"));
    }

    @Test
    public void prettyPrint_PrimitiveString_IsTrimmedAndReturnedUnchanged() {
        assertEquals("\"hello world\"", JsonPrettyPrinter.prettyPrint("   \"hello world\"   "));
    }

    @Test
    public void prettyPrint_EmptyObject_NoFormattingChanges() {
        assertEquals("{}", JsonPrettyPrinter.prettyPrint("{}"));
        assertEquals("{}", JsonPrettyPrinter.prettyPrint("   {}   "));
    }

    @Test
    public void prettyPrint_EmptyArray_NoFormattingChanges() {
        assertEquals("[]", JsonPrettyPrinter.prettyPrint("[]"));
        assertEquals("[]", JsonPrettyPrinter.prettyPrint("\n [] \t"));
    }

    @Test
    public void prettyPrint_SimpleObject_FormattedWithIndentation() {
        String compact = "{\"a\":1,\"b\":2}";
        String expected =
                "{\n" +
                "  \"a\":1,\n" +
                "  \"b\":2\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void prettyPrint_SimpleArray_FormattedWithIndentation() {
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
    public void prettyPrint_NestedObjectAndArray_ComplexFormatting() {
        String compact = "{\"obj\":{\"x\":10},\"list\":[1,{\"y\":2}]}";
        String expected =
                "{\n" +
                "  \"obj\":{\n" +
                "    \"x\":10\n" +
                "  },\n" +
                "  \"list\":[\n" +
                "    1,\n" +
                "    {\n" +
                "      \"y\":2\n" +
                "    }\n" +
                "  ]\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void prettyPrint_StringContainingEscapedQuotes_IsPreserved() {
        String compact = "{\"text\":\"He said \\\"Hi\\\"\"}";
        String expected =
                "{\n" +
                "  \"text\":\"He said \\\"Hi\\\"\"\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void prettyPrint_StringContainingEscapedBackslashes_IsPreserved() {
        String compact = "{\"path\":\"C:\\\\temp\\\\file.txt\"}";
        String expected =
                "{\n" +
                "  \"path\":\"C:\\\\temp\\\\file.txt\"\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void prettyPrint_NoExtraSpaceAfterColon() {
        String compact = "{\"key\":\"value\"}";
        // The colon must be directly followed by the value, no space is added by the printer
        assertTrue(JsonPrettyPrinter.prettyPrint(compact).contains("\":\""));
    }

    @Test
    public void prettyPrint_WhitespaceInsideInput_IsIgnoredExceptInStrings() {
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

    /* -------------------------------------------------------------
     *  Indirect tests for the private helper methods via prettyPrint
     *  ------------------------------------------------------------- */

    @Test
    public void prettyPrint_ObjectWithImmediatelyClosingBrace_NoNewlineBeforeClosing() {
        // The object {"empty":{}} should not produce a blank line before the inner closing brace
        String compact = "{\"empty\":{}}";
        String expected =
                "{\n" +
                "  \"empty\":{}\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void prettyPrint_ArrayWithImmediatelyClosingBracket_NoNewlineBeforeClosing() {
        // The array {"arr":[[]]} – inner empty array should be printed as []
        String compact = "{\"arr\":[[]]}";
        String expected =
                "{\n" +
                "  \"arr\":[\n" +
                "    []\n" +
                "  ]\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void prettyPrint_MixedPrimitiveAndObject_HandlesNumbersCorrectly() {
        String compact = "{\"num\":0.001,\"bool\":false,\"nullVal\":null}";
        String expected =
                "{\n" +
                "  \"num\":0.001,\n" +
                "  \"bool\":false,\n" +
                "  \"nullVal\":null\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }
}
