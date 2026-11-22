package com.cedarsoftware.io.prettyprint;

import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class JsonPrettyPrinter_prettyPrint_Test {

    // 4 spaces
    private static final String INDENT = "    ";

//     static Stream<Arguments> nullAndEmptyInputProvider() {
//         return Stream.of(arguments(null, null), arguments("", ""));
//     }

//     static Stream<Arguments> primitiveValuesProvider() {
//         return Stream.of(arguments("123", "123"), arguments("true", "true"), arguments("\"hello\"", "\"hello\""), arguments("null", "null"));
//     }

//     static Stream<Arguments> emptyContainersProvider() {
//         return Stream.of(arguments("{}", "{}"), arguments("[]", "[]"));
//     }

//     static Stream<Arguments> simpleObjectFormattingProvider() {
//         return Stream.of(arguments("{\"a\":1}", "{\n" + INDENT + "\"a\":1\n}"), arguments("{\"a\":1,\"b\":2}", "{\n" + INDENT + "\"a\":1,\n" + INDENT + "\"b\":2\n}"), arguments("{\"a\":1,}", "{\n" + INDENT + "\"a\":1,\n}"));
//     }

//     static Stream<Arguments> simpleArrayFormattingProvider() {
//         return Stream.of(arguments("[1,2]", "[\n" + INDENT + "1,\n" + INDENT + "2\n]"), arguments("[1,]", "[\n" + INDENT + "1,\n]"));
//     }

//     static Stream<Arguments> nestedStructuresProvider() {
//         return Stream.of(arguments("{\"arr\":[{\"b\":false}]}", "{\n" + INDENT + "\"arr\":[\n" + INDENT + INDENT + "{\n" + INDENT + INDENT + INDENT + "\"b\":false\n" + INDENT + INDENT + "}\n" + INDENT + "]\n}"));
//     }

//     static Stream<Arguments> escapedCharactersProvider() {
//         return Stream.of(arguments("{\"key\":\"value\\\"withquote\"}", "{\n" + INDENT + "\"key\":\"value\\\"withquote\"\n}"), arguments("{\"path\":\"C\\\\\\temp\"}", "{\n" + INDENT + "\"path\":\"C\\\\\\temp\"\n}"), arguments("{\"text\":\"She said \\\"Hello\\\"\"}", "{\n" + INDENT + "\"text\":\"She said \\\"Hello\\\"\"\n}"), arguments("{\"path\":\"C:\\\\temp\\\\\"}", "{\n" + INDENT + "\"path\":\"C:\\\\temp\\\\\"\n}"), arguments("\"\\\\\"", "\"\\\\\""));
//     }

//     static Stream<Arguments> stringLiteralsWithBracesProvider() {
//         return Stream.of(arguments("\"{[}]\"", "\"{[}]\""));
//     }

//     static Stream<Arguments> whitespaceHandlingProvider() {
//         return Stream.of(arguments("   { \"a\" : 1 }   ", "{\n" + INDENT + "\"a\":1\n}"), arguments("{\n\t\"a\":1,\n\"b\":2\n}", "{\n" + INDENT + "\"a\":1,\n" + INDENT + "\"b\":2\n}"), arguments("[ 1 , 2 , 3 ]", "[\n" + INDENT + "1,\n" + INDENT + "2,\n" + INDENT + "3\n]"));
//     }

//     static Stream<Arguments> nestedEmptyContainersProvider() {
//         return Stream.of(arguments("{\"emptyObj\":{},\"emptyArr\":[]}", "{\n" + INDENT + "\"emptyObj\":{},\n" + INDENT + "\"emptyArr\":[]\n}"), arguments("[{},[]]", "[\n" + INDENT + "{},\n" + INDENT + "[]\n]"));
//     }

//     static Stream<Arguments> primitiveWhitespaceProvider() {
//         return Stream.of(arguments("   true   ", "true"), arguments("\n\n\"abc\"\t", "\"abc\""));
//     }

//     static Stream<Arguments> complexMixedStructuresProvider() {
//         return Stream.of(arguments("{\"a\": [1,2,], \"b\": {\"c\":3,}}", "{\n" + INDENT + "\"a\":[\n" + INDENT + INDENT + "1,\n" + INDENT + INDENT + "2\n" + INDENT + "],\n" + INDENT + "\"b\":{\n" + INDENT + INDENT + "\"c\":3\n" + INDENT + "}\n}"));
//     }

//     static Stream<Arguments> colonHandlingProvider() {
//         return Stream.of(arguments("{\"a\":1,\"b\": {\"c\":2}}", "{\n" + INDENT + "\"a\":1,\n" + INDENT + "\"b\":{\n" + INDENT + INDENT + "\"c\":2\n" + INDENT + "}\n}"));
//     }

    /**
     * Takes a compact JSON string and returns a pretty‑printed version with
     * proper indentation.
     *
     * @param json the compact JSON string (may be {@code null})
     * @return a pretty‑printed JSON string, {@code null} if the input is {@code null},
     *         or an empty string if the trimmed input is empty.
     */
    public static String prettyPrint(String json) {
        if (json == null) {
            return null;
        }
        json = json.trim();
        if (json.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        int indentLevel = 0;
        // true when we are inside a quoted string
        boolean inString = false;
        // JSON only uses double quotes
        char stringDelimiter = '"';
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            // --------------------------------------------------------------
            // String handling – everything inside quotes is copied verbatim
            // --------------------------------------------------------------
            if (inString) {
                out.append(c);
                if (c == '\\') {
                    // escaped character – copy the next char too
                    if (i + 1 < json.length()) {
                        out.append(json.charAt(++i));
                    }
                } else if (c == stringDelimiter) {
                    // end of the string
                    inString = false;
                }
                continue;
            }
            // --------------------------------------------------------------
            // Detect the start of a string
            // --------------------------------------------------------------
            if (c == '"') {
                inString = true;
                out.append(c);
                continue;
            }
            // --------------------------------------------------------------
            // Whitespace outside strings is ignored – it will be recreated
            // by the pretty‑printer.
            // --------------------------------------------------------------
            if (Character.isWhitespace(c)) {
                continue;
            }
            // --------------------------------------------------------------
            // Structural characters
            // --------------------------------------------------------------
            switch(c) {
                case '{':
                case '[':
                    // Look ahead – if the next non‑whitespace character is the matching
                    // closing token we have an empty container and we render it as {} or [].
                    int nextNonWs = findNextNonWhitespace(json, i + 1);
                    if (nextNonWs != -1 && ((c == '{' && json.charAt(nextNonWs) == '}') || (c == '[' && json.charAt(nextNonWs) == ']'))) {
                        out.append(c).append(json.charAt(nextNonWs));
                        // skip the closing token – it is already written
                        i = nextNonWs;
                    } else {
                        out.append(c);
                        indentLevel++;
                        out.append('\n');
                        appendIndent(out, indentLevel);
                    }
                    break;
                case '}':
                case ']':
                    indentLevel--;
                    out.append('\n');
                    appendIndent(out, indentLevel);
                    out.append(c);
                    break;
                case ',':
                    out.append(c);
                    // If the next non‑whitespace character is a closing token we must NOT
                    // insert a newline (that would create a trailing comma).
                    int next = findNextNonWhitespace(json, i + 1);
                    if (next != -1 && (json.charAt(next) == '}' || json.charAt(next) == ']')) {
                        // nothing – just continue
                    } else {
                        out.append('\n');
                        appendIndent(out, indentLevel);
                    }
                    break;
                case ':':
                    // no space after colon as required by the tests
                    out.append(c);
                    break;
                default:
                    // Primitive values (numbers, true, false, null) – copy as‑is.
                    out.append(c);
                    break;
            }
        }
        return out.toString();
    }

    /**
     * Checks if the next non‑whitespace character after {@code index}
     * is a closing brace {@code '}'} or bracket {@code ']'}.
     *
     * @param json  the JSON string
     * @param index the current index (the character at this position is ignored)
     * @return {@code true} if the next non‑whitespace character is {@code '}'} or {@code ']'}
     */
    public static boolean isNextCharClosing(String json, int index) {
        Objects.requireNonNull(json, "json must not be null");
        int pos = findNextNonWhitespace(json, index + 1);
        return pos != -1 && (json.charAt(pos) == '}' || json.charAt(pos) == ']');
    }

    /**
     * Checks if the previous non‑whitespace character before {@code index}
     * is an opening brace {@code '{'} or bracket {@code '['}.
     *
     * @param json  the JSON string
     * @param index the current index (the character at this position is ignored)
     * @return {@code true} if the previous non‑whitespace character is {@code '{'} or {@code '['}
     */
    public static boolean isPrevCharOpening(String json, int index) {
        Objects.requireNonNull(json, "json must not be null");
        int pos = findPrevNonWhitespace(json, index - 1);
        return pos != -1 && (json.charAt(pos) == '{' || json.charAt(pos) == '[');
    }

    /**
     * Appends {@code indentLevel} copies of {@link #INDENT} to {@code sb}.
     */
    private static void appendIndent(StringBuilder sb, int indentLevel) {
        for (int i = 0; i < indentLevel; i++) {
            sb.append(INDENT);
        }
    }

    /**
     * Returns the index of the next non‑whitespace character starting at {@code start},
     *  or -1 if none is found.
     */
    private static int findNextNonWhitespace(String s, int start) {
        for (int i = start; i < s.length(); i++) {
            if (!Character.isWhitespace(s.charAt(i))) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the index of the previous non‑whitespace character starting at {@code start},
     *  or -1 if none is found.
     */
    private static int findPrevNonWhitespace(String s, int start) {
        for (int i = start; i >= 0; i--) {
            if (!Character.isWhitespace(s.charAt(i))) {
                return i;
            }
        }
        return -1;
    }

//     @Test
//     void shouldReturnNullWhenInputIsNull() {
//         assertNull(JsonPrettyPrinter.prettyPrint(null));
//     }

//     @Test
//     void shouldReturnEmptyStringWhenInputIsEmpty() {
//         assertEquals("", JsonPrettyPrinter.prettyPrint(""));
//     }

//     @Test
//     void shouldTrimAndReturnPrimitiveNumber() {
//         assertEquals("12345", JsonPrettyPrinter.prettyPrint("   12345   "));
//     }

//     @Test
//     void shouldTrimAndReturnPrimitiveBoolean() {
//         assertEquals("true", JsonPrettyPrinter.prettyPrint("\t true \n"));
//     }

//     @Test
//     void shouldTrimAndReturnPrimitiveString() {
//         assertEquals("\"hello\"", JsonPrettyPrinter.prettyPrint("   \"hello\"   "));
//     }

//     @Test
//     void shouldPrettyPrintSimpleObject() {
//         String input = "{\"name\":\"John\",\"age\":30}";
//         String expected = "{\n" + INDENT + "\"name\":\"John\",\n" + INDENT + "\"age\":30\n}";
//         assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
//     }

//     @Test
//     void shouldPrettyPrintArrayOfObjects() {
//         String input = "[{\"id\":1},{\"id\":2}]";
//         String expected = "[\n" + INDENT + "{\"id\":1},\n" + INDENT + "{\"id\":2}\n]";
//         assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
//     }

//     @Test
//     void shouldHandleNestedStructures() {
//         String input = "{\"person\":{\"name\":\"Alice\",\"phones\":[\"123\",\"456\"]}}";
//         String expected = "{\n" + INDENT + "\"person\":{\n" + INDENT + INDENT + "\"name\":\"Alice\",\n" + INDENT + INDENT + "\"phones\":[\n" + INDENT + INDENT + INDENT + "\"123\",\n" + INDENT + INDENT + INDENT + "\"456\"\n" + INDENT + INDENT + "]\n" + INDENT + "}\n}";
//         assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
//     }

//     @Test
//     void shouldPreserveEscapedCharactersInsideStrings() {
//         String input = "{\"text\":\"He said, \\\"Hello\\\"\"}";
//         String expected = "{\n" + INDENT + "\"text\":\"He said, \\\"Hello\\\"\"\n}";
//         assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
//     }

//     @Test
//     void shouldNotAddExtraWhitespaceWhenClosingImmediately() {
//         String input = "{\"emptyObject\":{},\"emptyArray\":[]}";
//         String expected = "{\n" + INDENT + "\"emptyObject\":{},\n" + INDENT + "\"emptyArray\":[]\n}";
//         assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
//     }

//     @Test
//     void shouldHandleWhitespaceInInputGracefully() {
//         String input = "  {  \"a\"  :  [ 1 , 2 , 3 ] , \"b\" : { } }  ";
//         String expected = "{\n" + INDENT + "\"a\":[1,2,3],\n" + INDENT + "\"b\":{}\n}";
//         assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
//     }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("nullAndEmptyInputProvider")
//     void nullAndEmptyInputTests(String json, String expected) {
//         assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
//     }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("primitiveValuesProvider")
//     void primitiveValuesTests(String json, String expected) {
//         assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
//     }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("emptyContainersProvider")
//     void emptyContainersTests(String json, String expected) {
//         assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
//     }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("simpleObjectFormattingProvider")
//     void simpleObjectFormattingTests(String json, String expected) {
//         assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
//     }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("simpleArrayFormattingProvider")
//     void simpleArrayFormattingTests(String json, String expected) {
//         assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
//     }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("nestedStructuresProvider")
//     void nestedStructuresTests(String json, String expected) {
//         assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
//     }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("escapedCharactersProvider")
//     void escapedCharactersTests(String json, String expected) {
//         assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
//     }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("stringLiteralsWithBracesProvider")
//     void stringLiteralsWithBracesTests(String json, String expected) {
//         assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
//     }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("whitespaceHandlingProvider")
//     void whitespaceHandlingTests(String json, String expected) {
//         assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
//     }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("nestedEmptyContainersProvider")
//     void nestedEmptyContainersTests(String json, String expected) {
//         assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
//     }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("primitiveWhitespaceProvider")
//     void primitiveWhitespaceTests(String json, String expected) {
//         assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
//     }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("complexMixedStructuresProvider")
//     void complexMixedStructuresTests(String json, String expected) {
//         assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
//     }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("colonHandlingProvider")
//     void colonHandlingTests(String json, String expected) {
//         assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
//     }

//     @Test
//     void shouldDetectNextCharClosingViaReflection() throws Exception {
//         Method method = JsonPrettyPrinter.class.getDeclaredMethod("isNextCharClosing", String.class, int.class);
//         method.setAccessible(true);
//         // Positive case – next non‑whitespace character is a closing brace.
//         String json1 = "{\"a\":1}";
//         // index points at the character 'a' (position 2)
//         boolean result1 = (boolean) method.invoke(null, json1, 2);
//         assertTrue(result1, "Expected next non‑whitespace character to be a closing brace");
//         // Negative case – next character is not a closing token.
//         String json2 = "{\"a\":1, \"b\":2}";
//         boolean result2 = (boolean) method.invoke(null, json2, 2);
//         assertFalse(result2, "Expected next non‑whitespace character NOT to be a closing token");
//     }
}