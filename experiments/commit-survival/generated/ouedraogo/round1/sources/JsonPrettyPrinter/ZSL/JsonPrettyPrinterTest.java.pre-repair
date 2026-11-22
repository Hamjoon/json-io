package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class JsonPrettyPrinterTest {

    /*-------------------- prettyPrint public method --------------------*/

    @Test
    public void testPrettyPrint_NullAndEmpty() {
        assertNull(JsonPrettyPrinter.prettyPrint(null));
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));
        // whitespace only should be trimmed to empty string
        assertEquals("", JsonPrettyPrinter.prettyPrint("   "));
    }

    @Test
    public void testPrettyPrint_PrimitiveValues() throws Exception {
        // String primitive (including quotes)
        assertEquals("\"hello\"", JsonPrettyPrinter.prettyPrint("\"hello\""));
        // Number primitive
        assertEquals("42", JsonPrettyPrinter.prettyPrint("42"));
        assertEquals("-3.14", JsonPrettyPrinter.prettyPrint("-3.14"));
        // Boolean primitive
        assertEquals("true", JsonPrettyPrinter.prettyPrint("true"));
        assertEquals("false", JsonPrettyPrinter.prettyPrint("false"));
        // Null primitive
        assertEquals("null", JsonPrettyPrinter.prettyPrint("null"));
    }

    @Test
    public void testPrettyPrint_SimpleObject() {
        String compact = "{\"a\":1,\"b\":2}";
        String expected = "{\n  \"a\":1,\n  \"b\":2\n}";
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
    public void testPrettyPrint_ArrayOnly() {
        String compact = "[1,2,3]";
        String expected = "[\n  1,\n  2,\n  3\n]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void testPrettyPrint_EmptyObjectAndArray() {
        assertEquals("{}", JsonPrettyPrinter.prettyPrint("{}"));
        assertEquals("[]", JsonPrettyPrinter.prettyPrint("[]"));
    }

    @Test
    public void testPrettyPrint_WithEscapedQuotesAndBackslashes() {
        String compact = "{\"text\":\"He said \\\"Hello\\\" and left\",\"path\":\"C:\\\\temp\\\\file.txt\"}";
        String expected =
                "{\n" +
                "  \"text\":\"He said \\\"Hello\\\" and left\",\n" +
                "  \"path\":\"C:\\\\temp\\\\file.txt\"\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    /*-------------------- Private helper methods via reflection --------------------*/

    private Method getPrivateStaticMethod(String name, Class<?>... paramTypes) throws Exception {
        Method m = JsonPrettyPrinter.class.getDeclaredMethod(name, paramTypes);
        assertTrue(Modifier.isStatic(m.getModifiers()));
        m.setAccessible(true);
        return m;
    }

    @Test
    public void testIsJsonNull() throws Exception {
        Method m = getPrivateStaticMethod("isJsonNull", String.class);
        assertTrue((Boolean) m.invoke(null, "null"));
        assertFalse((Boolean) m.invoke(null, "NULL"));
        assertFalse((Boolean) m.invoke(null, "\"null\""));
    }

    @Test
    public void testIsJsonBoolean() throws Exception {
        Method m = getPrivateStaticMethod("isJsonBoolean", String.class);
        assertTrue((Boolean) m.invoke(null, "true"));
        assertTrue((Boolean) m.invoke(null, "false"));
        assertFalse((Boolean) m.invoke(null, "True"));
        assertFalse((Boolean) m.invoke(null, "0"));
    }

    @Test
    public void testIsJsonNumber() throws Exception {
        Method m = getPrivateStaticMethod("isJsonNumber", String.class);
        assertTrue((Boolean) m.invoke(null, "0"));
        assertTrue((Boolean) m.invoke(null, "-123"));
        assertTrue((Boolean) m.invoke(null, "3.1415"));
        assertTrue((Boolean) m.invoke(null, "1e6"));
        assertFalse((Boolean) m.invoke(null, "NaN"));
        assertFalse((Boolean) m.invoke(null, "\"123\""));
    }

    @Test
    public void testIsJsonString() throws Exception {
        Method m = getPrivateStaticMethod("isJsonString", String.class);
        assertTrue((Boolean) m.invoke(null, "\"hello\""));
        assertTrue((Boolean) m.invoke(null, "\"\""));
        assertFalse((Boolean) m.invoke(null, "hello"));
        assertFalse((Boolean) m.invoke(null, "\"unclosed"));
    }

    @Test
    public void testIsPrimitive() throws Exception {
        Method m = getPrivateStaticMethod("isPrimitive", String.class);
        assertTrue((Boolean) m.invoke(null, "null"));
        assertTrue((Boolean) m.invoke(null, "true"));
        assertTrue((Boolean) m.invoke(null, "\"abc\""));
        assertTrue((Boolean) m.invoke(null, "123"));
        assertFalse((Boolean) m.invoke(null, "{}"));
        assertFalse((Boolean) m.invoke(null, "[]"));
        assertFalse((Boolean) m.invoke(null, "{\"a\":1}"));
    }

    @Test
    public void testIsNextCharClosing() throws Exception {
        Method m = getPrivateStaticMethod("isNextCharClosing", String.class, int.class);
        String json = "{\"a\":[]}";
        // index of '[' is 5, next non-whitespace char is ']'
        assertTrue((Boolean) m.invoke(null, json, json.indexOf('[')));
        // index of '{' is 0, next non-whitespace char is '"', not closing
        assertFalse((Boolean) m.invoke(null, json, 0));
    }

    @Test
    public void testIsPrevCharOpening() throws Exception {
        Method m = getPrivateStaticMethod("isPrevCharOpening", String.class, int.class);
        String json = "[{\"a\":1}]";
        // index of ']' at end, previous non-whitespace char is '}'
        assertFalse((Boolean) m.invoke(null, json, json.lastIndexOf(']')));
        // index of '}' just before ']', previous non-whitespace char is '{'
        int closeBraceIdx = json.lastIndexOf('}');
        assertTrue((Boolean) m.invoke(null, json, closeBraceIdx));
    }

    @Test
    public void testAppendIndentation() throws Exception {
        Method m = getPrivateStaticMethod("appendIndentation", StringBuilder.class, int.class);
        StringBuilder sb = new StringBuilder();
        // indentLevel = 0 -> nothing added
        m.invoke(null, sb, 0);
        assertEquals("", sb.toString());

        // indentLevel = 1 -> 2 spaces
        m.invoke(null, sb, 1);
        assertEquals("  ", sb.toString());

        // indentLevel = 3 -> total 8 spaces (previous 2 + 6)
        m.invoke(null, sb, 3);
        assertEquals("        ", sb.toString()); // 8 spaces
    }

    @Test
    public void testIsNextCharClosing_EdgeCases() throws Exception {
        Method m = getPrivateStaticMethod("isNextCharClosing", String.class, int.class);
        // No characters after index
        assertFalse((Boolean) m.invoke(null, "{}", 1)); // index of '}'
        // Whitespace after index before closing
        assertTrue((Boolean) m.invoke(null, "{  }", 0)); // after '{' next non-ws is '}'
    }

    @Test
    public void testIsPrevCharOpening_EdgeCases() throws Exception {
        Method m = getPrivateStaticMethod("isPrevCharOpening", String.class, int.class);
        // No characters before index
        assertFalse((Boolean) m.invoke(null, "[]", 0)); // index of '['
        // Whitespace before index before opening
        assertTrue((Boolean) m.invoke(null, " { ", 2)); // index of '}'
    }
}
