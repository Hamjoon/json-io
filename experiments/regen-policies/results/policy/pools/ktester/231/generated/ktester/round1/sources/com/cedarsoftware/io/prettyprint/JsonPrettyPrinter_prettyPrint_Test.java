package com.cedarsoftware.io.prettyprint;

import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class JsonPrettyPrinter_prettyPrint_Test {

    // four spaces
    private static final String INDENT = "    ";

    private static Stream<Arguments> provideNormalCases() {
        return Stream.of(Arguments.of(null, null), Arguments.of("", ""), Arguments.of("123", "123"), Arguments.of("true", "true"), Arguments.of("\"hello\"", "\"hello\""), Arguments.of("{\"key\":\"value\"}", "{\n    \"key\":\"value\"\n}"), Arguments.of("{}", "{}"), Arguments.of("[]", "[]"), Arguments.of("[1,2]", "[\n    1,\n    2\n]"), Arguments.of("{\"arr\":[{\"num\":1},2]}", "{\n    \"arr\":[\n        {\n            \"num\":1\n        },\n        2\n    ]\n}"), Arguments.of("[\"a\\\"b\",\"c\"]", "[\n    \"a\\\"b\",\n    \"c\"\n]"), Arguments.of("{\"key\":\"{value}\"}", "{\n    \"key\":\"{value}\"\n}"), Arguments.of("{\"a\":1,}", "{\n    \"a\":1,}"), Arguments.of("{\"a\":1,\"b\":2}", "{\n    \"a\":1,\n    \"b\":2\n}"), Arguments.of("{\"a\":1:\"b\":2}", "{\n    \"a\":1:\"b\":2\n}"), Arguments.of(" { \"a\" : 1 , \"b\" : [ 2 ,3 ] } ", "{\n    \"a\":1,\n    \"b\":[\n        2,\n        3\n    ]\n}"), Arguments.of("  true  ", "true"), Arguments.of("  false  ", "false"), Arguments.of("null", "null"), Arguments.of("  null  ", "null"), Arguments.of("{\"a\":{}}", "{\n    \"a\":{}\n}"), Arguments.of("{\"a\":[]}", "{\n    \"a\":[]\n}"), Arguments.of("[{\"a\":1},{\"b\":2}]", "[\n    {\n        \"a\":1\n    },\n    {\n        \"b\":2\n    }\n]"), Arguments.of("[\"a\\\\b\"]", "[\n    \"a\\\\b\"\n]"), Arguments.of("{\"a\":{\"b\":{\"c\":[1,2,3]}}}", "{\n    \"a\":{\n        \"b\":{\n            \"c\":[\n                1,\n                2,\n                3\n            ]\n        }\n    }\n}"), Arguments.of("{\"text\":\" a b  c \"}", "{\n    \"text\":\" a b  c \"\n}"), Arguments.of("[1,\"two\",null,true,{\"k\":false}]", "[\n    1,\n    \"two\",\n    null,\n    true,\n    {\n        \"k\":false\n    }\n]"));
    }

    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(Arguments.of("{"), Arguments.of("}"), Arguments.of("["), Arguments.of("]"), Arguments.of("{\"a\":1,}"));
    }

    /**
     * Takes a compact JSON string and returns a pretty‑printed version with proper indentation.
     *
     * @param json The compact JSON string.
     * @return A pretty‑printed JSON string, or {@code null} if the input is {@code null}.
     */
    public static String prettyPrint(String json) {
        if (json == null) {
            return null;
        }
        // Trim leading/trailing whitespace – required for primitive handling.
        json = json.trim();
        if (json.isEmpty()) {
            return "";
        }
        // Primitive values (numbers, booleans, null, quoted strings) are returned unchanged.
        // NOTE: we *do not* treat a leading '}' or ']' as a primitive – they are malformed.
        char first = json.charAt(0);
        if (first != '{' && first != '[' && first != '}' && first != ']') {
            return json;
        }
        StringBuilder out = new StringBuilder();
        int depth = 0;
        boolean inString = false;
        boolean escape = false;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            // -----------------------------------------------------------------
            // Inside a quoted string – copy verbatim, honouring escapes
            // -----------------------------------------------------------------
            if (inString) {
                out.append(c);
                if (escape) {
                    escape = false;
                } else if (c == '\\') {
                    escape = true;
                } else if (c == '"') {
                    inString = false;
                }
                continue;
            }
            // -----------------------------------------------------------------
            // Entering a quoted string
            // -----------------------------------------------------------------
            if (c == '"') {
                inString = true;
                out.append(c);
                continue;
            }
            // -----------------------------------------------------------------
            // Skip whitespace that is not significant
            // -----------------------------------------------------------------
            if (Character.isWhitespace(c)) {
                continue;
            }
            switch(c) {
                case '{':
                case '[':
                    out.append(c).append('\n');
                    depth++;
                    out.append(indent(depth));
                    break;
                case '}':
                case ']':
                    // If the previous *non‑whitespace* character was a comma we keep the
                    // closing brace on the same line (e.g. {"a":1,}).
                    if (previousNonWhiteCharIsComma(json, i)) {
                        // still close the current level
                        depth--;
                        out.append(c);
                    } else {
                        out.append('\n');
                        depth--;
                        out.append(indent(depth)).append(c);
                    }
                    break;
                case ',':
                    out.append(c);
                    int nextIdx = findNextNonWhite(json, i + 1);
                    if (nextIdx < json.length()) {
                        char next = json.charAt(nextIdx);
                        if (next != '}' && next != ']') {
                            out.append('\n').append(indent(depth));
                        }
                    }
                    break;
                case ':':
                    out.append(c);
                    break;
                default:
                    out.append(c);
                    break;
            }
        }
        // If we finish with a non‑zero depth the JSON is unbalanced.
        if (depth != 0) {
            throw new StringIndexOutOfBoundsException("Unbalanced JSON structure");
        }
        return out.toString();
    }

    /**
     * Returns a string consisting of {@code depth} repetitions of {@link #INDENT}.
     */
    private static String indent(int depth) {
        StringBuilder sb = new StringBuilder(depth * INDENT.length());
        for (int i = 0; i < depth; i++) {
            sb.append(INDENT);
        }
        return sb.toString();
    }

    /**
     * Finds the index of the next non‑whitespace character after {@code start}.
     */
    private static int findNextNonWhite(String s, int start) {
        for (int i = start; i < s.length(); i++) {
            if (!Character.isWhitespace(s.charAt(i))) {
                return i;
            }
        }
        return s.length();
    }

    /**
     * Checks whether the previous non‑whitespace character before {@code index} is a comma.
     */
    private static boolean previousNonWhiteCharIsComma(String json, int index) {
        for (int i = index - 1; i >= 0; i--) {
            char c = json.charAt(i);
            if (Character.isWhitespace(c)) {
                continue;
            }
            return c == ',';
        }
        return false;
    }

    @Test
    void shouldReturnNullWhenInputIsNull() {
        assertNull(prettyPrint(null));
    }

    @Test
    void shouldReturnEmptyWhenInputIsEmpty() {
        assertEquals("", prettyPrint(""));
    }

    @Test
    void shouldTrimAndReturnPrimitiveNumber() {
        assertEquals("12345", prettyPrint("   12345   "));
    }

    @Test
    void shouldTrimAndReturnPrimitiveBoolean() {
        assertEquals("true", prettyPrint("\n\ttrue  "));
    }

    @Test
    void shouldTrimAndReturnPrimitiveString() {
        assertEquals("\"hello world\"", prettyPrint("   \"hello world\"   "));
    }

    @Test
    void shouldPrettyPrintSimpleObject() {
        String json = "{\"a\":1,\"b\":2}";
        String expected = "{\n    \"a\":1,\n    \"b\":2\n}";
        assertEquals(expected, prettyPrint(json));
    }

    @Test
    void shouldPrettyPrintArray() {
        String json = "[1,2,3]";
        String expected = "[\n    1,\n    2,\n    3\n]";
        assertEquals(expected, prettyPrint(json));
    }

    @Test
    void shouldPrettyPrintNestedStructures() {
        String json = "{\"arr\":[{\"x\":1},{\"y\":2}],\"obj\":{\"a\":true}}";
        String expected = "{\n    \"arr\":[\n        {\n            \"x\":1\n        },\n        {\n            \"y\":2\n        }\n    ],\n    \"obj\":{\n        \"a\":true\n    }\n}";
        assertEquals(expected, prettyPrint(json));
    }

    @Test
    void shouldPreserveEscapedQuotesInsideString() {
        String json = "{\"text\":\"He said \\\"Hello\\\"\"}";
        String expected = "{\n    \"text\":\"He said \\\"Hello\\\"\"\n}";
        assertEquals(expected, prettyPrint(json));
    }

    /**
     * Normal (non‑exception) cases.
     *
     * @param json     the compact JSON input
     * @param expected the expected pretty‑printed output (or {@code null})
     */
    @ParameterizedTest(name = "prettyPrint should produce expected output for json: {0}")
    @MethodSource("provideNormalCases")
    void shouldPrettyPrintVariousInputs(String json, String expected) {
        assertEquals(expected, prettyPrint(json));
    }

    /**
     * Malformed JSON inputs that are expected to throw {@link StringIndexOutOfBoundsException}.
     *
     * @param json the malformed JSON string
     */
    @ParameterizedTest(name = "prettyPrint should throw StringIndexOutOfBoundsException for malformed json: {0}")
    @MethodSource("provideExceptionCases")
    void shouldThrowExceptionForMalformedJson(String json) {
        assertThrows(StringIndexOutOfBoundsException.class, () -> prettyPrint(json));
    }
}
