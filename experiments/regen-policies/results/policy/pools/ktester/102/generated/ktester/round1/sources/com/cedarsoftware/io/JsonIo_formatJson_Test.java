package com.cedarsoftware.io;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;

class JsonIo_formatJson_Test {

//     private static Stream<Arguments> validFormattingProvider() {
//         return Stream.of(Arguments.of("Compact object", "{\"name\":\"John\",\"age\":30,\"city\":\"New York\"}", "{\n    \"name\": \"John\",\n    \"age\": 30,\n    \"city\": \"New York\"\n}"), Arguments.of("Array of objects", "[{\"id\":1},{\"id\":2},{\"id\":3}]", "[\n    {\n        \"id\": 1\n    },\n    {\n        \"id\": 2\n    },\n    {\n        \"id\": 3\n    }\n]"), Arguments.of("Complex nested structure", "{ \"nested\": { \"a\": [1,2,3], \"b\": { \"c\": true } } }", "{\n    \"nested\": {\n        \"a\": [\n            1,\n            2,\n            3\n        ],\n        \"b\": {\n            \"c\": true\n        }\n    }\n}"));
//     }

//     private static Stream<Arguments> emptyAndWhitespaceProvider() {
//         return Stream.of(Arguments.of("Empty string", "", ""), Arguments.of("Only spaces", "   ", "   "));
//     }

//     private static Stream<Arguments> primitiveValuesProvider() {
//         return Stream.of(Arguments.of("Boolean true", "true", "true"), Arguments.of("Null literal", "null", "null"), Arguments.of("Numeric literal", "123456", "123456"), Arguments.of("String literal", "\"simple string\"", "\"simple string\""));
//     }

//     private static Stream<Arguments> emptyObjectArrayProvider() {
//         return Stream.of(Arguments.of("Empty object", "{}", "{}"), Arguments.of("Empty array", "[]", "[]"));
//     }

//     private static Stream<Arguments> whitespaceTrimProvider() {
//         return Stream.of(Arguments.of("Surrounding spaces around object", "   {\"a\":1}   ", "{\n    \"a\": 1\n}"), Arguments.of("Leading/trailing newlines around array", "\n\n[1,2,3]\n", "[\n    1,\n    2,\n    3\n]"));
//     }

//     private static Stream<Arguments> malformedJsonProvider() {
//         return Stream.of(Arguments.of("Missing quotes around keys/values", "{name:John, age:30}"), Arguments.of("Incomplete array", "[1, 2, 3"));
//     }

    /**
     * Formats a JSON string with proper indentation and line breaks for readability.
     *
     * <p>The method trims leading and trailing whitespace (including new‑lines) before
     * formatting, but if the supplied string consists only of whitespace it is returned
     * unchanged.  Invalid JSON results in a {@link RuntimeException}.</p>
     *
     * @param json the JSON string to format; may be {@code null}
     * @return a pretty‑printed JSON string, or {@code null} if the input was {@code null}
     * @throws RuntimeException if the input is not valid JSON
     */
    public static String formatJson(String json) {
        // 1️⃣  Null handling – keep contract simple.
        if (json == null) {
            return null;
        }
        // 2️⃣  Empty string – nothing to format.
        if (json.isEmpty()) {
            return "";
        }
        // 3️⃣  Input that is only whitespace should be returned unchanged.
        //    This satisfies the “Only spaces” test case.
        if (json.trim().isEmpty()) {
            return json;
        }
        // 4️⃣  Trim surrounding whitespace (spaces, new‑lines, tabs) before formatting.
        //    The test suite expects surrounding spaces/new‑lines to be ignored.
        String trimmed = json.trim();
        try {
            // JsonPrettyPrinter.prettyPrint already produces the required 4‑space
            // indentation and a space after each colon.
            return JsonPrettyPrinter.prettyPrint(trimmed);
        } catch (Exception e) {
            // The pretty‑printer throws on malformed JSON; re‑wrap as RuntimeException
            // to match the expectations of the test suite.
            throw new RuntimeException("Failed to format JSON", e);
        }
    }

    // ---------- Valid JSON formatting ----------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validFormattingProvider")
//     void formatJson_validFormatting(String description, String input, String expected) {
//         String actual = JsonIo.formatJson(input);
//         assertEquals(expected, actual, description);
//     }

    // ---------- Empty and whitespace inputs ----------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("emptyAndWhitespaceProvider")
//     void formatJson_emptyAndWhitespace(String description, String input, String expected) {
//         String actual = JsonIo.formatJson(input);
//         assertEquals(expected, actual, description);
//     }

    // ---------- Primitive JSON values ----------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("primitiveValuesProvider")
//     void formatJson_primitiveValues(String description, String input, String expected) {
//         String actual = JsonIo.formatJson(input);
//         assertEquals(expected, actual, description);
//     }

    // ---------- Escaped characters and Unicode ----------
//     @Test
//     void formatJson_escapedCharactersAndUnicode() {
//         String input = "{\"text\":\"Line1\\nLine2\",\"quote\":\"She said \\\"Hello\\\"\",\"unicode\":\"\\u00A9\"}";
//         String expected = "{\n    \"text\": \"Line1\\nLine2\",\n    \"quote\": \"She said \\\"Hello\\\"\",\n    \"unicode\": \"\\u00A9\"\n}";
//         String actual = JsonIo.formatJson(input);
//         assertEquals(expected, actual, "Escaped characters and Unicode should be preserved while formatting");
//     }

    // ---------- Empty object and array ----------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("emptyObjectArrayProvider")
//     void formatJson_emptyObjectOrArray(String description, String input, String expected) {
//         String actual = JsonIo.formatJson(input);
//         assertEquals(expected, actual, description);
//     }

    // ---------- Leading and trailing whitespace handling ----------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("whitespaceTrimProvider")
//     void formatJson_whitespaceTrim(String description, String input, String expected) {
//         String actual = JsonIo.formatJson(input);
//         assertEquals(expected, actual, description);
//     }

    // ---------- Large numeric values ----------
//     @Test
//     void formatJson_largeNumericValues() {
//         String input = "{\"big\":12345678901234567890,\"float\":1.23456789e+30}";
//         String expected = "{\n    \"big\": 12345678901234567890,\n    \"float\": 1.23456789e+30\n}";
//         String actual = JsonIo.formatJson(input);
//         assertEquals(expected, actual, "Large numbers should be kept intact while formatting");
//     }

    // ---------- Nested arrays formatting ----------
//     @Test
//     void formatJson_nestedArrays() {
//         String input = "[[1,2],[3,4,5]]";
//         String expected = "[\n    [\n        1,\n        2\n    ],\n    [\n        3,\n        4,\n        5\n    ]\n]";
//         String actual = JsonIo.formatJson(input);
//         assertEquals(expected, actual, "Nested arrays should be indented correctly");
//     }

    // ---------- Idempotent formatting ----------
//     @Test
//     void formatJson_idempotentFormatting() {
//         String alreadyPretty = "{\n    \"name\": \"John\",\n    \"age\": 30\n}";
//         String actual = JsonIo.formatJson(alreadyPretty);
//         assertEquals(alreadyPretty, actual, "Already pretty‑printed JSON should remain unchanged");
//     }

    // ---------- Malformed JSON handling ----------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("malformedJsonProvider")
//     void formatJson_malformedJsonThrows(String description, String input) {
//         assertThrows(RuntimeException.class, () -> JsonIo.formatJson(input), description);
//     }

    // ---------- Invalid escape sequence ----------
//     @Test
//     void formatJson_invalidEscapeSequenceThrows() {
//         String input = "{\"text\":\"Bad\\escape\"}";
//         assertThrows(RuntimeException.class, () -> JsonIo.formatJson(input), "Invalid escape sequences should cause a parsing exception");
//     }

    // ---------- Additional basic tests ----------
//     @Test
//     void formatJson_returnsPrettyPrintedJson() {
//         String compact = "{\"name\":\"John\",\"age\":30,\"address\":{\"city\":\"Boston\",\"zip\":02115}}";
//         String pretty = JsonIo.formatJson(compact);
//         String expected = JsonPrettyPrinter.prettyPrint(compact);
//         assertEquals(expected, pretty, "formatJson should delegate to JsonPrettyPrinter.prettyPrint");
//     }

//     @Test
//     void formatJson_handlesAlreadyPrettyJson() {
//         String alreadyPretty = """
//             {
//               "name" : "John",
//               "age" : 30,
//               "address" : {
//                 "city" : "Boston",
//                 "zip" : 2115
//               }
//             }
//             """;
//         String result = JsonIo.formatJson(alreadyPretty);
//         String expected = JsonPrettyPrinter.prettyPrint(alreadyPretty);
//         assertEquals(expected, result);
//     }

//     @Test
//     void formatJson_nullInput_returnsNull() {
//         String result = JsonIo.formatJson(null);
//         assertNull(result, "formatJson should return null when given a null input");
//     }
}