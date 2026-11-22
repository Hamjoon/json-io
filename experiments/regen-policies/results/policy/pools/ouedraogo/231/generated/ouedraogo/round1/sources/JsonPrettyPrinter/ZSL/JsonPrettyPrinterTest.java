package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class JsonPrettyPrinterTest {

    // ---------- public prettyPrint tests ----------

    @Test
    public void testPrettyPrintNullPrimitive() {
        assertEquals("null", JsonPrettyPrinter.prettyPrint("null"));
    }

    @Test
    public void testPrettyPrintBooleanTrue() {
        assertEquals("true", JsonPrettyPrinter.prettyPrint("true"));
    }

    @Test
    public void testPrettyPrintBooleanFalse() {
        assertEquals("false", JsonPrettyPrinter.prettyPrint("false"));
    }

    @Test
    public void testPrettyPrintNumber() {
        assertEquals("12345", JsonPrettyPrinter.prettyPrint("12345"));
        assertEquals("-3.14e2", JsonPrettyPrinter.prettyPrint("-3.14e2"));
    }

    @Test
    public void testPrettyPrintStringPrimitive() {
        assertEquals("\"hello world\"", JsonPrettyPrinter.prettyPrint("\"hello world\""));
    }

    @Test
    public void testPrettyPrintEmptyObject() {
        assertEquals("{}", JsonPrettyPrinter.prettyPrint("{}"));
    }

    @Test
    public void testPrettyPrintEmptyArray() {
        assertEquals("[]", JsonPrettyPrinter.prettyPrint("[]"));
    }

    @Test
    public void testPrettyPrintSimpleObject() {
        String compact = "{\"a\":1,\"b\":2}";
        String expected = "{\n" +
                "  \"a\":1,\n" +
                "  \"b\":2\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void testPrettyPrintNestedObjectAndArray() {
        String compact = "{\"arr\":[1,2,{\"x\":null}],\"empty\":{}}";
        String expected = "{\n" +
                "  \"arr\":[\n" +
                "    1,\n" +
                "    2,\n" +
                "    {\n" +
                "      \"x\":null\n" +
                "    }\n" +
                "  ],\n" +
                "  \"empty\":{}\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void testPrettyPrintStringWithEscapes() {
        // JSON: {"text":"He said \"Hi\" and \\"}
        String compact = "{\"text\":\"He said \\\"Hi\\\" and \\\\\"}\"";
        String expected = "{\n" +
                "  \"text\":\"He said \\\"Hi\\\" and \\\\\\\"\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void testPrettyPrintTrimsInput() {
        assertEquals("true", JsonPrettyPrinter.prettyPrint("   true   "));
        assertEquals("{\n  \"a\":1\n}", JsonPrettyPrinter.prettyPrint("  {\"a\":1}  "));
    }

    // ---------- private helper method tests via reflection ----------

    private Method getPrivateMethod(String name, Class<?>... params) throws Exception {
        Method m = JsonPrettyPrinter.class.getDeclaredMethod(name, params);
        m.setAccessible(true);
        return m;
    }

    @Test
    public void testIsJsonNull() throws Exception {
        Method m = getPrivateMethod("isJsonNull", String.class);
        assertTrue((Boolean) m.invoke(null, "null"));
        assertFalse((Boolean) m.invoke(null, "\"null\""));
    }

    @Test
    public void testIsJsonBoolean() throws Exception {
        Method m = getPrivateMethod("isJsonBoolean", String.class);
        assertTrue((Boolean) m.invoke(null, "true"));
        assertTrue((Boolean) m.invoke(null, "false"));
        assertFalse((Boolean) m.invoke(null, "True"));
    }

    @Test
    public void testIsJsonNumber() throws Exception {
        Method m = getPrivateMethod("isJsonNumber", String.class);
        assertTrue((Boolean) m.invoke(null, "0"));
        assertTrue((Boolean) m.invoke(null, "-12.34"));
        assertTrue((Boolean) m.invoke(null, "6e7"));
        assertFalse((Boolean) m.invoke(null, "12a"));
    }

    @Test
    public void testIsJsonString() throws Exception {
        Method m = getPrivateMethod("isJsonString", String.class);
        assertTrue((Boolean) m.invoke(null, "\"abc\""));
        assertFalse((Boolean) m.invoke(null, "abc"));
        assertFalse((Boolean) m.invoke(null, "\"abc"));
    }

    @Test
    public void testIsPrimitive() throws Exception {
        Method m = getPrivateMethod("isPrimitive", String.class);
        assertTrue((Boolean) m.invoke(null, "null"));
        assertTrue((Boolean) m.invoke(null, "true"));
        assertTrue((Boolean) m.invoke(null, "123"));
        assertTrue((Boolean) m.invoke(null, "\"hello\""));
        assertFalse((Boolean) m.invoke(null, "{\"a\":1}"));
    }

    @Test
    public void testIsNextCharClosing() throws Exception {
        Method m = getPrivateMethod("isNextCharClosing", String.class, int.class);
        String json = "{\"a\":{}}";
        int innerOpen = json.indexOf('{', 1); // index of the inner '{'
        assertTrue((Boolean) m.invoke(null, json, innerOpen)); // next non‑ws is '}'

        int outerOpen = json.indexOf('{'); // outer '{'
        assertFalse((Boolean) m.invoke(null, json, outerOpen)); // next non‑ws is '"'
    }

    @Test
    public void testIsPrevCharOpening() throws Exception {
        Method m = getPrivateMethod("isPrevCharOpening", String.class, int.class);
        String json = "{\"a\":{}}";
        int innerClose = json.lastIndexOf('}'); // last '}'
        assertTrue((Boolean) m.invoke(null, json, innerClose)); // previous non‑ws is '{'

        int outerClose = json.lastIndexOf('}', json.length() - 2); // the one before last
        assertFalse((Boolean) m.invoke(null, json, outerClose)); // previous non‑ws is ':'
    }

    @Test
    public void testAppendIndentation() throws Exception {
        Method m = getPrivateMethod("appendIndentation", StringBuilder.class, int.class);
        StringBuilder sb = new StringBuilder();
        m.invoke(null, sb, 3); // 3 levels -> 6 spaces
        assertEquals("      ", sb.toString());
    }
}
