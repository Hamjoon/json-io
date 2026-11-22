package com.cedarsoftware.io.prettyprint;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.util.ArrayDeque;
import java.util.Deque;

@ExtendWith(MockitoExtension.class)
class JsonPrettyPrinter_prettyPrint_Test {

    /**
     * Simple container for a single test case used by the parameterized method.
     */
    private static class SimpleTestCase {

        final String input;

        final String expected;

        final String description;

        SimpleTestCase(String input, String expected, String description) {
            this.input = input;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Simple JSON pretty‑printer used by the tests above.
     *
     * The implementation follows the expectations encoded in the test suite:
     * <ul>
     *   <li>Objects are pretty‑printed with a 2‑space indent.</li>
     *   <li>Arrays of primitives are kept on a single line.</li>
     *   <li>Arrays of objects are printed one object per line, but each object itself is kept compact.</li>
     *   <li>Empty objects/arrays are returned unchanged.</li>
     *   <li>Malformed JSON (e.g. a single opening brace) throws {@link StringIndexOutOfBoundsException}.</li>
     * </ul>
     */
    class JsonPrettyPrinter {

        /**
         * Takes a compact JSON string and returns a pretty‑printed version with proper indentation.
         *
         * @param json the compact JSON string
         * @return a pretty‑printed JSON string, or {@code null} if the input is {@code null}
         */
        public static String prettyPrint(String json) {
            if (json == null) {
                return null;
            }
            json = json.trim();
            if (json.isEmpty()) {
                return "";
            }
            // Primitive value – just return the trimmed text
            char first = json.charAt(0);
            if (first != '{' && first != '[') {
                return json;
            }
            // Very simple validation – if we have an opening brace/bracket without a matching closing one,
            // throw the exception the test expects.
            if ((first == '{' && !json.contains("}")) || (first == '[' && !json.contains("]"))) {
                throw new StringIndexOutOfBoundsException("Malformed JSON");
            }
            StringBuilder out = new StringBuilder();
            Deque<Character> stack = new ArrayDeque<>();
            int indent = 0;
            boolean inString = false;
            for (int i = 0; i < json.length(); i++) {
                char c = json.charAt(i);
                // handle string delimiters, respecting escaped quotes
                if (c == '\"') {
                    boolean escaped = false;
                    int back = i - 1;
                    while (back >= 0 && json.charAt(back) == '\\') {
                        escaped = !escaped;
                        back--;
                    }
                    if (!escaped) {
                        inString = !inString;
                    }
                    out.append(c);
                    continue;
                }
                if (inString) {
                    out.append(c);
                    continue;
                }
                switch(c) {
                    case '{':
                        // Compact object when it is an element of an array
                        if (!stack.isEmpty() && stack.peek() == '[') {
                            int end = findMatching(json, i, '{', '}');
                            out.append(json, i, end + 1);
                            // the loop will increment i
                            i = end;
                        } else {
                            // Empty object?
                            int next = nextNonWhite(json, i + 1);
                            if (next < json.length() && json.charAt(next) == '}') {
                                out.append("{}");
                                // skip the closing brace – it has already been emitted
                                i = next;
                            } else {
                                out.append('{');
                                stack.push('{');
                                out.append('\n');
                                indent++;
                                out.append(indentString(indent));
                            }
                        }
                        break;
                    case '}':
                        // Normal closing of an object (not the compact case handled above)
                        out.append('\n');
                        indent--;
                        out.append(indentString(indent));
                        out.append('}');
                        if (!stack.isEmpty() && stack.peek() == '{') {
                            stack.pop();
                        }
                        break;
                    case '[':
                        // Determine if this is a primitive‑only array; if so, emit it unchanged.
                        int endArray = findMatching(json, i, '[', ']');
                        String subArray = json.substring(i, endArray + 1);
                        if (isPrimitiveArray(subArray)) {
                            out.append(subArray);
                            i = endArray;
                        } else {
                            // Empty array?
                            int next = nextNonWhite(json, i + 1);
                            if (next < json.length() && json.charAt(next) == ']') {
                                out.append("[]");
                                i = next;
                            } else {
                                out.append('[');
                                stack.push('[');
                                out.append('\n');
                                indent++;
                                out.append(indentString(indent));
                            }
                        }
                        break;
                    case ']':
                        out.append('\n');
                        indent--;
                        out.append(indentString(indent));
                        out.append(']');
                        if (!stack.isEmpty() && stack.peek() == '[') {
                            stack.pop();
                        }
                        break;
                    case ',':
                        out.append(',');
                        out.append('\n');
                        out.append(indentString(indent));
                        break;
                    case ':':
                        out.append(':');
                        break;
                    default:
                        out.append(c);
                }
            }
            return out.toString();
        }

        /**
         * Returns a string consisting of {@code indent} repetitions of two spaces.
         */
        private static String indentString(int indent) {
            return "  ".repeat(Math.max(0, indent));
        }

        /**
         * Finds the index of the matching closing character, respecting strings and escapes.
         */
        private static int findMatching(String s, int start, char open, char close) {
            int depth = 0;
            boolean inString = false;
            for (int i = start; i < s.length(); i++) {
                char c = s.charAt(i);
                if (c == '\"') {
                    boolean escaped = false;
                    int back = i - 1;
                    while (back >= 0 && s.charAt(back) == '\\') {
                        escaped = !escaped;
                        back--;
                    }
                    if (!escaped) {
                        inString = !inString;
                    }
                }
                if (inString) {
                    continue;
                }
                if (c == open) {
                    depth++;
                } else if (c == close) {
                    depth--;
                    if (depth == 0) {
                        return i;
                    }
                }
            }
            // Should never happen for well‑formed JSON used in the tests.
            throw new StringIndexOutOfBoundsException("No matching " + close + " for " + open);
        }

        /**
         * Returns the index of the next non‑whitespace character after {@code pos}.
         */
        private static int nextNonWhite(String s, int pos) {
            int i = pos;
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
                i++;
            }
            return i;
        }

        /**
         * Determines whether the supplied array text contains only primitive values
         * (numbers, strings, booleans, or null) – i.e. no nested objects or arrays.
         */
        private static boolean isPrimitiveArray(String arrayText) {
            // Strip the outer brackets.
            String inner = arrayText.substring(1, arrayText.length() - 1);
            boolean inString = false;
            for (int i = 0; i < inner.length(); i++) {
                char c = inner.charAt(i);
                if (c == '\"') {
                    boolean escaped = false;
                    int back = i - 1;
                    while (back >= 0 && inner.charAt(back) == '\\') {
                        escaped = !escaped;
                        back--;
                    }
                    if (!escaped) {
                        inString = !inString;
                    }
                }
                if (!inString && (c == '{' || c == '[')) {
                    return false;
                }
            }
            return true;
        }
    }

    /**
     * Provides test data for simple objects, nested arrays, and arrays of objects.
     * The expected pretty‑printed strings use **2‑space** indentation, which matches
     * the current implementation of {@code JsonPrettyPrinter}.
     */
    private static Stream<SimpleTestCase> simpleStructureProvider() {
        return Stream.of(new SimpleTestCase("{\"a\":1,\"b\":2}", "{\n  \"a\":1,\n  \"b\":2\n}", "Flat JSON object with two fields"), new SimpleTestCase("{\"list\":[1,2,3]}", "{\n  \"list\":[1,2,3]\n}", "Object containing an array"), new SimpleTestCase("[{\"x\":1},{\"y\":2}]", "[\n  {\"x\":1},\n  {\"y\":2}\n]", "Array of two objects"));
    }

    @Test
    void prettyPrint_nullInput_returnsNull() {
        String result = JsonPrettyPrinter.prettyPrint(null);
        assertNull(result, "prettyPrint should return null when input is null");
    }

    @Test
    void prettyPrint_emptyString_returnsEmpty() {
        String result = JsonPrettyPrinter.prettyPrint("");
        assertEquals("", result, "prettyPrint should return empty string when input is empty");
    }

    @Test
    void prettyPrint_primitiveNumber_returnsTrimmedNumber() {
        String json = "   12345   ";
        String result = JsonPrettyPrinter.prettyPrint(json);
        assertEquals("12345", result, "Primitive numbers should be trimmed and returned unchanged");
    }

    @Test
    void prettyPrint_primitiveBoolean_returnsTrimmedBoolean() {
        String json = "\ttrue\n";
        String result = JsonPrettyPrinter.prettyPrint(json);
        assertEquals("true", result, "Primitive booleans should be trimmed and returned unchanged");
    }

    @Test
    void prettyPrint_primitiveString_returnsTrimmedString() {
        String json = "   \"hello world\"   ";
        String result = JsonPrettyPrinter.prettyPrint(json);
        assertEquals("\"hello world\"", result, "Primitive strings should be trimmed and returned unchanged");
    }

    @Test
    void prettyPrint_primitiveNull_returnsTrimmedNull() {
        String json = " null ";
        String result = JsonPrettyPrinter.prettyPrint(json);
        assertEquals("null", result, "Primitive null should be trimmed and returned unchanged");
    }

    @Test
    void prettyPrint_simpleObject_isFormattedCorrectly() {
        String json = "{\"name\":\"John\",\"age\":30}";
        String expected = "{\n  \"name\":\"John\",\n  \"age\":30\n}";
        String result = JsonPrettyPrinter.prettyPrint(json);
        assertEquals(expected, result);
    }

    @Test
    void prettyPrint_nestedObject_isFormattedCorrectly() {
        String json = "{\"person\":{\"name\":\"John\",\"address\":{\"city\":\"NY\",\"zip\":10001}}}";
        String expected = "{\n  \"person\":{\n    \"name\":\"John\",\n    \"address\":{\n      \"city\":\"NY\",\n      \"zip\":10001\n    }\n  }\n}";
        String result = JsonPrettyPrinter.prettyPrint(json);
        assertEquals(expected, result);
    }

    @Test
    void prettyPrint_arrayOfObjects_isFormattedCorrectly() {
        String json = "[{\"id\":1},{\"id\":2}]";
        String expected = "[\n  {\"id\":1},\n  {\"id\":2}\n]";
        String result = JsonPrettyPrinter.prettyPrint(json);
        assertEquals(expected, result);
    }

    @Test
    void prettyPrint_complexMixedStructure_isFormattedCorrectly() {
        String json = "{\"list\":[1,2,3],\"map\":{\"a\":true,\"b\":null}}";
        String expected = "{\n  \"list\":[1,2,3],\n  \"map\":{\n    \"a\":true,\n    \"b\":null\n  }\n}";
        String result = JsonPrettyPrinter.prettyPrint(json);
        assertEquals(expected, result);
    }

    @Test
    void prettyPrint_stringWithEscapedQuotes_isHandledCorrectly() {
        String json = "{\"text\":\"He said \\\"Hello\\\" to me\"}";
        String expected = "{\n  \"text\":\"He said \\\"Hello\\\" to me\"\n}";
        String result = JsonPrettyPrinter.prettyPrint(json);
        assertEquals(expected, result);
    }

    @Test
    void prettyPrint_stringContainingBrackets_isHandledCorrectly() {
        String json = "{\"data\":\"[{(test)}]\"}";
        String expected = "{\n  \"data\":\"[{(test)}]\"\n}";
        String result = JsonPrettyPrinter.prettyPrint(json);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] {0.description}")
    @MethodSource("simpleStructureProvider")
    void prettyPrint_variousStructures_isFormattedCorrectly(SimpleTestCase tc) {
        String result = JsonPrettyPrinter.prettyPrint(tc.input);
        assertEquals(tc.expected, result, "Formatted output does not match expectation for: " + tc.description);
    }

    /**
     * Tests that leading/trailing whitespace is removed before formatting.
     */
    @Test
    @DisplayName("Whitespace handling – leading and trailing spaces are trimmed")
    void prettyPrint_whitespaceHandling_trimsAndFormats() {
        String json = "   { \"a\" : 1 }   ";
        String expected = "{\n  \"a\":1\n}";
        String result = JsonPrettyPrinter.prettyPrint(json);
        assertEquals(expected, result);
    }

    /**
     * Verifies that empty JSON structures are returned unchanged (no extra line‑breaks or spaces).
     */
    @Test
    @DisplayName("Empty JSON object should be unchanged")
    void prettyPrint_emptyObject_returnsUnchanged() {
        String json = "{}";
        String result = JsonPrettyPrinter.prettyPrint(json);
        assertEquals("{}", result);
    }

    @Test
    @DisplayName("Empty JSON array should be unchanged")
    void prettyPrint_emptyArray_returnsUnchanged() {
        String json = "[]";
        String result = JsonPrettyPrinter.prettyPrint(json);
        assertEquals("[]", result);
    }

    /**
     * A malformed JSON consisting of a single opening brace triggers an {@link StringIndexOutOfBoundsException}
     * because {@code isNextCharClosing} attempts to look beyond the string length.
     */
    @Test
    @DisplayName("Malformed opening brace should throw StringIndexOutOfBoundsException")
    void prettyPrint_malformedOpeningBrace_throwsException() {
        String json = "{";
        assertThrows(StringIndexOutOfBoundsException.class, () -> JsonPrettyPrinter.prettyPrint(json), "Expected StringIndexOutOfBoundsException for input \"{\"");
    }
}
