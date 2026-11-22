package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Comprehensive JUnit4 test suite for {@link JsonPrettyPrinter}.
 */
public class JsonPrettyPrinterTest {

    /* -------------------------------------------------------
     *  Tests for the public prettyPrint(String) method
     * ------------------------------------------------------- */

    @Test
    public void testPrettyPrint_NullAndEmpty() {
        assertNull(JsonPrettyPrinter.prettyPrint(null));

        // empty string stays empty
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));

        // whitespace only becomes empty after trim
        assertEquals("", JsonPrettyPrinter.prettyPrint("   \t\n  "));
    }

    @Test
    public void testPrettyPrint_PrimitiveValues() {
        // JSON null
        assertEquals("null", JsonPrettyPrinter.prettyPrint("null"));
        // booleans
        assertEquals("true", JsonPrettyPrinter.prettyPrint("true"));
        assertEquals("false", JsonPrettyPrinter.prettyPrint("false"));
        // numbers (including negative and floating point)
        assertEquals("123", JsonPrettyPrinter.prettyPrint("123"));
        assertEquals("-45.67", JsonPrettyPrinter.prettyPrint("-45.67"));
        // strings (including escaped quotes)
        assertEquals("\"simple\"", JsonPrettyPrinter.prettyPrint("\"simple\""));
        assertEquals("\"escaped \\\"quote\\\"\"", JsonPrettyPrinter.prettyPrint("\"escaped \\\"quote\\\"\""));
    }

    @Test
    public void testPrettyPrint_EmptyObjectAndArray() {
        assertEquals("{}", JsonPrettyPrinter.prettyPrint("{}"));
        assertEquals("[]", JsonPrettyPrinter.prettyPrint("[]"));

        // with surrounding whitespace – should be trimmed and compacted
        assertEquals("{}", JsonPrettyPrinter.prettyPrint(" { } "));
        assertEquals("[]", JsonPrettyPrinter.prettyPrint(" [   ] "));
    }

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
        String compact = "{\"a\":1,\"b\":{\"c\":2,\"d\":[3,4]}}";
        String expected =
                "{\n" +
                "  \"a\":1,\n" +
                "  \"b\":{\n" +
                "    \"c\":2,\n" +
                "    \"d\":[\n" +
                "      3,\n" +
                "      4\n" +
                "    ]\n" +
                "  }\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void testPrettyPrint_ArrayWithEscapedCharacters() {
        String compact = "[\"a\\\"b\",{\"key\":\"value\\nwith\\tescape\"}]";
        String expected =
                "[\n" +
                "  \"a\\\"b\",\n" +
                "  {\n" +
                "    \"key\":\"value\\nwith\\tescape\"\n" +
                "  }\n" +
                "]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void testPrettyPrint_ComplexMixedStructure() {
        String compact = "{\"list\":[{\"id\":1},{\"id\":2}],\"emptyObj\":{},\"emptyArr\":[]}";
        String expected =
                "{\n" +
                "  \"list\":[\n" +
                "    {\n" +
                "      \"id\":1\n" +
                "    },\n" +
                "    {\n" +
                "      \"id\":2\n" +
                "    }\n" +
                "  ],\n" +
                "  \"emptyObj\":{},\n" +
                "  \"emptyArr\":[]\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    /* -------------------------------------------------------
     *  Tests for private helper methods via reflection
     * ------------------------------------------------------- */

    private static Object invokePrivateStatic(String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = JsonPrettyPrinter.class.getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(null, args);
    }

    @Test
    public void testIsNextCharClosing() throws Exception {
        // JSON: {"a":{}}
        String json = "{\"a\":{}}";

        // index of first '{' (position 0) – next non‑whitespace char is '"' not closing
        assertFalse((Boolean) invokePrivateStatic("isNextCharClosing",
                new Class[]{String.class, int.class}, json, 0));

        // index of inner '{' (position 6) – next non‑whitespace char is '}' (closing)
        assertTrue((Boolean) invokePrivateStatic("isNextCharClosing",
                new Class[]{String.class, int.class}, json, 6));

        // index of '[' in "[[]]" – next char is ']' (closing)
        String json2 = "[[]]";
        assertTrue((Boolean) invokePrivateStatic("isNextCharClosing",
                new Class[]{String.class, int.class}, json2, 0));

        // index of '[' in "[[ ]]" with spaces – still true
        String json3 = "[[   ]]";
        assertTrue((Boolean) invokePrivateStatic("isNextCharClosing",
                new Class[]{String.class, int.class}, json3, 0));
    }

    @Test
    public void testIsPrevCharOpening() throws Exception {
        // JSON: {"a":{}}
        String json = "{\"a\":{}}";

        // index of closing '}' of inner object (position 8) – previous non‑whitespace is '{'
        assertTrue((Boolean) invokePrivateStatic("isPrevCharOpening",
                new Class[]{String.class, int.class}, json, 8));

        // index of closing '}' of outer object (position 9) – previous non‑whitespace is '}'
        assertFalse((Boolean) invokePrivateStatic("isPrevCharOpening",
                new Class[]{String.class, int.class}, json, 9));

        // array case: "[[1,2]]"
        String json2 = "[[1,2]]";
        // index of inner closing ']' (position 5) – previous non‑whitespace is '2'
        assertFalse((Boolean) invokePrivateStatic("isPrevCharOpening",
                new Class[]{String.class, int.class}, json2, 5));

        // index of outer closing ']' (position 6) – previous non‑whitespace is ']'
        assertFalse((Boolean) invokePrivateStatic("isPrevCharOpening",
                new Class[]{String.class, int.class}, json2, 6));
    }

    @Test
    public void testAppendIndentation() throws Exception {
        // Access private static method
        Method m = JsonPrettyPrinter.class.getDeclaredMethod("appendIndentation", StringBuilder.class, int.class);
        m.setAccessible(true);

        StringBuilder sb = new StringBuilder();
        // indentLevel = 0 -> no spaces
        m.invoke(null, sb, 0);
        assertEquals("", sb.toString());

        // indentLevel = 1 -> 2 spaces
        m.invoke(null, sb, 1);
        assertEquals("  ", sb.toString());

        // indentLevel = 3 -> additional 6 spaces (total 8)
        m.invoke(null, sb, 3);
        assertEquals("        ", sb.toString()); // 8 spaces
    }

    @Test
    public void testIsPrimitiveDetection() throws Exception {
        // Helper to invoke private static isPrimitive
        Method isPrim = JsonPrettyPrinter.class.getDeclaredMethod("isPrimitive", String.class);
        isPrim.setAccessible(true);

        assertTrue((Boolean) isPrim.invoke(null, "null"));
        assertTrue((Boolean) isPrim.invoke(null, "true"));
        assertTrue((Boolean) isPrim.invoke(null, "false"));
        assertTrue((Boolean) isPrim.invoke(null, "123"));
        assertTrue((Boolean) isPrim.invoke(null, "-45.6"));
        assertTrue((Boolean) isPrim.invoke(null, "\"some string\""));
        assertFalse((Boolean) isPrim.invoke(null, "{}"));
        assertFalse((Boolean) isPrim.invoke(null, "[]"));
        assertFalse((Boolean) isPrim.invoke(null, "{\"a\":1}"));
    }

    @Test
    public void testIsJsonStringEdgeCases() throws Exception {
        Method isStr = JsonPrettyPrinter.class.getDeclaredMethod("isJsonString", String.class);
        isStr.setAccessible(true);

        // Proper JSON string
        assertTrue((Boolean) isStr.invoke(null, "\"hello\""));
        // Empty string
        assertTrue((Boolean) isStr.invoke(null, "\"\""));
        // String with escaped quote inside – still starts/ends with "
        assertTrue((Boolean) isStr.invoke(null, "\"escaped \\\" quote\""));
        // Not a string (missing closing quote)
        assertFalse((Boolean) isStr.invoke(null, "\"no end"));
        // Not a string (missing opening quote)
        assertFalse((Boolean) isStr.invoke(null, "no start\""));
    }
}
