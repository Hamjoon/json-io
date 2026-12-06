package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link JsonPrettyPrinter}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Public {@code prettyPrint} handling of null/empty/whitespace input.</li>
 *   <li>Primitive JSON values (null, booleans, numbers, strings).</li>
 *   <li>Objects, arrays, nested structures and proper indentation.</li>
 *   <li>Escaped characters inside JSON strings.</li>
 *   <li>Private helper methods via reflection:
 *       <ul>
 *           <li>{@code isPrimitive}</li>
 *           <li>{@code isNextCharClosing}</li>
 *           <li>{@code isPrevCharOpening}</li>
 *           <li>{@code appendIndentation}</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * The private methods are exercised through reflection because they are not part of the public API,
 * yet full coverage is required.
 */
public class JsonPrettyPrinterTest {

    // ----------------------------------------------------------------------
    // Public API tests – prettyPrint
    // ----------------------------------------------------------------------

    @Test
    public void testPrettyPrint_NullAndEmpty() {
        assertNull(JsonPrettyPrinter.prettyPrint(null));

        assertEquals("", JsonPrettyPrinter.prettyPrint(""));
        assertEquals("", JsonPrettyPrinter.prettyPrint("   \t\n"));
    }

    @Test
    public void testPrettyPrint_PrimitiveValues() {
        // null, booleans
        assertEquals("null", JsonPrettyPrinter.prettyPrint("null"));
        assertEquals("true", JsonPrettyPrinter.prettyPrint("true"));
        assertEquals("false", JsonPrettyPrinter.prettyPrint("false"));

        // numbers (int, negative, floating point, scientific)
        assertEquals("123", JsonPrettyPrinter.prettyPrint("123"));
        assertEquals("-45.6", JsonPrettyPrinter.prettyPrint("-45.6"));
        assertEquals("6.022e23", JsonPrettyPrinter.prettyPrint("6.022e23"));

        // quoted string – note the surrounding quotes are part of the JSON primitive
        assertEquals("\"hello\"", JsonPrettyPrinter.prettyPrint("\"hello\""));
        // string with surrounding whitespace should be trimmed before the primitive check
        assertEquals("\"trim\"", JsonPrettyPrinter.prettyPrint("   \"trim\"   "));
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
    public void testPrettyPrint_NestedArrayAndObject() {
        String compact = "[{\"x\":[1,2]},{\"y\":null}]";
        String expected =
                "[\n" +
                "  {\n" +
                "    \"x\":[\n" +
                "      1,\n" +
                "      2\n" +
                "    ]\n" +
                "  },\n" +
                "  {\n" +
                "    \"y\":null\n" +
                "  }\n" +
                "]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void testPrettyPrint_EscapedQuotesInString() {
        // The JSON string contains an escaped double‑quote inside the value.
        String compact = "{\"text\":\"He said \\\"Hello\\\"\"}";
        String expected =
                "{\n" +
                "  \"text\":\"He said \\\"Hello\\\"\"\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    @Test
    public void testPrettyPrint_ArrayWithEmptyObjects() {
        String compact = "[{},[]]";
        String expected =
                "[\n" +
                "  {},\n" +
                "  []\n" +
                "]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }

    // ----------------------------------------------------------------------
    // Private helper methods – invoked via reflection
    // ----------------------------------------------------------------------

    private static Object invokePrivateStatic(String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = JsonPrettyPrinter.class.getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(null, args);
    }

    @Test
    public void testIsPrimitive() throws Exception {
        // true primitives
        assertTrue((Boolean) invokePrivateStatic("isPrimitive", new Class[]{String.class}, "null"));
        assertTrue((Boolean) invokePrivateStatic("isPrimitive", new Class[]{String.class}, "true"));
        assertTrue((Boolean) invokePrivateStatic("isPrimitive", new Class[]{String.class}, "false"));
        assertTrue((Boolean) invokePrivateStatic("isPrimitive", new Class[]{String.class}, "12345"));
        assertTrue((Boolean) invokePrivateStatic("isPrimitive", new Class[]{String.class}, "-3.14"));
        assertTrue((Boolean) invokePrivateStatic("isPrimitive", new Class[]{String.class}, "\"some text\""));

        // not primitives
        assertFalse((Boolean) invokePrivateStatic("isPrimitive", new Class[]{String.class}, "{}"));
        assertFalse((Boolean) invokePrivateStatic("isPrimitive", new Class[]{String.class}, "[]"));
        assertFalse((Boolean) invokePrivateStatic("isPrimitive", new Class[]{String.class}, "{\"a\":1}"));
    }

    @Test
    public void testIsNextCharClosing() throws Exception {
        String json = "{\"a\":{}}";

        // Index of the inner opening brace '{' (position 6)
        int openingBraceIdx = json.indexOf('{', json.indexOf('{') + 1);
        assertThat(openingBraceIdx, greaterThan(-1));

        Boolean result = (Boolean) invokePrivateStatic("isNextCharClosing",
                new Class[]{String.class, int.class}, json, openingBraceIdx);
        assertTrue("Next non‑whitespace char after inner '{' should be '}'", result);

        // A case where the next non‑whitespace char is NOT a closing brace/bracket
        String json2 = "{\"a\":[1,2]}";
        int arrayOpenIdx = json2.indexOf('[');
        Boolean result2 = (Boolean) invokePrivateStatic("isNextCharClosing",
                new Class[]{String.class, int.class}, json2, arrayOpenIdx);
        assertFalse(result2);
    }

    @Test
    public void testIsPrevCharOpening() throws Exception {
        String json = "{\"a\":{}}";

        // Index of the inner closing brace '}' (the one before the final '}')
        int innerCloseIdx = json.lastIndexOf('}');
        // The previous non‑whitespace character should be '{'
        Boolean result = (Boolean) invokePrivateStatic("isPrevCharOpening",
                new Class[]{String.class, int.class}, json, innerCloseIdx);
        assertTrue(result);

        // Negative case: previous non‑whitespace char is not an opening brace/bracket
        String json2 = "{\"a\":[1,2]}";
        int arrayCloseIdx = json2.lastIndexOf(']');
        Boolean result2 = (Boolean) invokePrivateStatic("isPrevCharOpening",
                new Class[]{String.class, int.class}, json2, arrayCloseIdx);
        assertFalse(result2);
    }

    @Test
    public void testAppendIndentation() throws Exception {
        StringBuilder sb = new StringBuilder();
        // indentLevel = 0 → no spaces
        invokePrivateStatic("appendIndentation", new Class[]{StringBuilder.class, int.class}, sb, 0);
        assertEquals("", sb.toString());

        // indentLevel = 1 → 2 spaces
        invokePrivateStatic("appendIndentation", new Class[]{StringBuilder.class, int.class}, sb, 1);
        assertEquals("  ", sb.toString());

        // indentLevel = 3 → 6 spaces (cumulative)
        invokePrivateStatic("appendIndentation", new Class[]{StringBuilder.class, int.class}, sb, 3);
        assertEquals("    " + "      ", sb.toString()); // 2 + 6 = 8 spaces total
        // verify exact count
        assertEquals(8, sb.length());
        for (int i = 0; i < sb.length(); i++) {
            assertEquals(' ', sb.charAt(i));
        }
    }
}
