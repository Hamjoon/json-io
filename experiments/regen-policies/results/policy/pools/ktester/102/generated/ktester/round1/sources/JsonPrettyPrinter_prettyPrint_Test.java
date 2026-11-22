package com.cedarsoftware.io.prettyprint;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Method;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * Tests for {@link JsonPrettyPrinter#prettyPrint(String)}.
 */
@ExtendWith(MockitoExtension.class)
class JsonPrettyPrinter_prettyPrint_Test {

    // 4 spaces
    private static final String INDENT = "    ";

    /* --------------------------------------------------------------------- *
     * Argument providers
     * --------------------------------------------------------------------- */

    static Stream<Arguments> nullAndEmptyInputProvider() {
        return Stream.of(arguments(null, null), arguments("", ""));
    }

    static Stream<Arguments> primitiveValuesProvider() {
        return Stream.of(
                arguments("123", "123"),
                arguments("true", "true"),
                arguments("\"hello\"", "\"hello\""),
                arguments("null", "null")
        );
    }

    static Stream<Arguments> emptyContainersProvider() {
        return Stream.of(arguments("{}", "{}"), arguments("[]", "[]"));
    }

    static Stream<Arguments> simpleObjectFormattingProvider() {
        return Stream.of(
                arguments("{\"a\":1}", "{\n" + INDENT + "\"a\":1\n}"),
                arguments("{\"a\":1,\"b\":2}", "{\n" + INDENT + "\"a\":1,\n" + INDENT + "\"b\":2\n}"),
                arguments("{\"a\":1,}", "{\n" + INDENT + "\"a\":1,\n}")
        );
    }

    static Stream<Arguments> simpleArrayFormattingProvider() {
        return Stream.of(
                arguments("[1,2]", "[\n" + INDENT + "1,\n" + INDENT + "2\n]"),
                arguments("[1,]", "[\n" + INDENT + "1,\n]")
        );
    }

    static Stream<Arguments> nestedStructuresProvider() {
        return Stream.of(arguments("{\"arr\":[{\"b\":false}]}", "{\n"
                + INDENT + "\"arr\":[\n"
                + INDENT + INDENT + "{\n"
                + INDENT + INDENT + INDENT + "\"b\":false\n"
                + INDENT + INDENT + "}\n"
                + INDENT + "]\n}"));
    }

    static Stream<Arguments> escapedCharactersProvider() {
        return Stream.of(
                arguments("{\"key\":\"value\\\"withquote\"}", "{\n" + INDENT + "\"key\":\"value\\\"withquote\"\n}"),
                arguments("{\"path\":\"C\\\\\\temp\"}", "{\n" + INDENT + "\"path\":\"C\\\\\\temp\"\n}"),
                arguments("{\"text\":\"She said \\\"Hello\\\"\"}", "{\n" + INDENT + "\"text\":\"She said \\\"Hello\\\"\"\n}"),
                arguments("{\"path\":\"C:\\\\temp\\\\\"}", "{\n" + INDENT + "\"path\":\"C:\\\\temp\\\\\"\n}"),
                arguments("\"\\\\\"", "\"\\\\\"")
        );
    }

    static Stream<Arguments> stringLiteralsWithBracesProvider() {
        return Stream.of(arguments("\"{[}]\"", "\"{[}]\""));
    }

    static Stream<Arguments> whitespaceHandlingProvider() {
        return Stream.of(
                arguments("   { \"a\" : 1 }   ", "{\n" + INDENT + "\"a\":1\n}"),
                arguments("{\n\t\"a\":1,\n\"b\":2\n}", "{\n" + INDENT + "\"a\":1,\n" + INDENT + "\"b\":2\n}"),
                arguments("[ 1 , 2 , 3 ]", "[\n" + INDENT + "1,\n" + INDENT + "2,\n" + INDENT + "3\n]")
        );
    }

    static Stream<Arguments> nestedEmptyContainersProvider() {
        return Stream.of(
                arguments("{\"emptyObj\":{},\"emptyArr\":[]}", "{\n"
                        + INDENT + "\"emptyObj\":{},\n"
                        + INDENT + "\"emptyArr\":[]\n}"),
                arguments("[{},[]]", "[\n" + INDENT + "{},\n" + INDENT + "[]\n]")
        );
    }

    static Stream<Arguments> primitiveWhitespaceProvider() {
        return Stream.of(
                arguments("   true   ", "true"),
                arguments("\n\n\"abc\"\t", "\"abc\"")
        );
    }

    static Stream<Arguments> complexMixedStructuresProvider() {
        return Stream.of(arguments("{\"a\": [1,2,], \"b\": {\"c\":3,}}", "{\n"
                + INDENT + "\"a\":[\n"
                + INDENT + INDENT + "1,\n"
                + INDENT + INDENT + "2\n"
                + INDENT + "],\n"
                + INDENT + "\"b\":{\n"
                + INDENT + INDENT + "\"c\":3\n"
                + INDENT + "}\n}"));
    }

    static Stream<Arguments> colonHandlingProvider() {
        return Stream.of(arguments("{\"a\":1,\"b\": {\"c\":2}}", "{\n"
                + INDENT + "\"a\":1,\n"
                + INDENT + "\"b\":{\n"
                + INDENT + INDENT + "\"c\":2\n"
                + INDENT + "}\n}"));
    }

    /* --------------------------------------------------------------------- *
     * Individual tests
     * --------------------------------------------------------------------- */

    @Test
    void shouldReturnNullWhenInputIsNull() {
        assertNull(JsonPrettyPrinter.prettyPrint(null));
    }

    @Test
    void shouldReturnEmptyStringWhenInputIsEmpty() {
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));
    }

    @Test
    void shouldTrimAndReturnPrimitiveNumber() {
        assertEquals("12345", JsonPrettyPrinter.prettyPrint("   12345   "));
    }

    @Test
    void shouldTrimAndReturnPrimitiveBoolean() {
        assertEquals("true", JsonPrettyPrinter.prettyPrint("\t true \n"));
    }

    @Test
    void shouldTrimAndReturnPrimitiveString() {
        assertEquals("\"hello\"", JsonPrettyPrinter.prettyPrint("   \"hello\"   "));
    }

    @Test
    void shouldPrettyPrintSimpleObject() {
        String input = "{\"name\":\"John\",\"age\":30}";
        String expected = "{\n"
                + INDENT + "\"name\":\"John\",\n"
                + INDENT + "\"age\":30\n}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    void shouldPrettyPrintArrayOfObjects() {
        String input = "[{\"id\":1},{\"id\":2}]";
        String expected = "[\n"
                + INDENT + "{\"id\":1},\n"
                + INDENT + "{\"id\":2}\n]";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    void shouldHandleNestedStructures() {
        String input = "{\"person\":{\"name\":\"Alice\",\"phones\":[\"123\",\"456\"]}}";
        String expected = "{\n"
                + INDENT + "\"person\":{\n"
                + INDENT + INDENT + "\"name\":\"Alice\",\n"
                + INDENT + INDENT + "\"phones\":[\n"
                + INDENT + INDENT + INDENT + "\"123\",\n"
                + INDENT + INDENT + INDENT + "\"456\"\n"
                + INDENT + INDENT + "]\n"
                + INDENT + "}\n}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    void shouldPreserveEscapedCharactersInsideStrings() {
        String input = "{\"text\":\"He said, \\\"Hello\\\"\"}";
        String expected = "{\n"
                + INDENT + "\"text\":\"He said, \\\"Hello\\\"\"\n}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    void shouldNotAddExtraWhitespaceWhenClosingImmediately() {
        String input = "{\"emptyObject\":{},\"emptyArray\":[]}";
        String expected = "{\n"
                + INDENT + "\"emptyObject\":{},\n"
                + INDENT + "\"emptyArray\":[]\n}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    @Test
    void shouldHandleWhitespaceInInputGracefully() {
        String input = "  {  \"a\"  :  [ 1 , 2 , 3 ] , \"b\" : { } }  ";
        String expected = "{\n"
                + INDENT + "\"a\":[1,2,3],\n"
                + INDENT + "\"b\":{}\n}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(input));
    }

    /* --------------------------------------------------------------------- *
     * Parameterized tests
     * --------------------------------------------------------------------- */

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("nullAndEmptyInputProvider")
    void nullAndEmptyInputTests(String json, String expected) {
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("primitiveValuesProvider")
    void primitiveValuesTests(String json, String expected) {
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("emptyContainersProvider")
    void emptyContainersTests(String json, String expected) {
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("simpleObjectFormattingProvider")
    void simpleObjectFormattingTests(String json, String expected) {
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("simpleArrayFormattingProvider")
    void simpleArrayFormattingTests(String json, String expected) {
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("nestedStructuresProvider")
    void nestedStructuresTests(String json, String expected) {
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("escapedCharactersProvider")
    void escapedCharactersTests(String json, String expected) {
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("stringLiteralsWithBracesProvider")
    void stringLiteralsWithBracesTests(String json, String expected) {
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("whitespaceHandlingProvider")
    void whitespaceHandlingTests(String json, String expected) {
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("nestedEmptyContainersProvider")
    void nestedEmptyContainersTests(String json, String expected) {
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("primitiveWhitespaceProvider")
    void primitiveWhitespaceTests(String json, String expected) {
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("complexMixedStructuresProvider")
    void complexMixedStructuresTests(String json, String expected) {
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("colonHandlingProvider")
    void colonHandlingTests(String json, String expected) {
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(json));
    }

    /* --------------------------------------------------------------------- *
     * Reflection test for private method
     * --------------------------------------------------------------------- */

    @Test
    void shouldDetectNextCharClosingViaReflection() throws Exception {
        Method method = JsonPrettyPrinter.class.getDeclaredMethod("isNextCharClosing", String.class, int.class);
        method.setAccessible(true);

        // Positive case – next non‑whitespace character is a closing brace.
        String json1 = "{\"a\":1}";
        // index points at the character 'a' (position 2)
        boolean result1 = (boolean) method.invoke(null, json1, 2);
        assertTrue(result1, "Expected next non‑whitespace character to be a closing brace");

        // Negative case – next character is not a closing token.
        String json2 = "{\"a\":1, \"b\":2}";
        boolean result2 = (boolean) method.invoke(null, json2, 2);
        assertFalse(result2, "Expected next non‑whitespace character NOT to be a closing token");
    }
}