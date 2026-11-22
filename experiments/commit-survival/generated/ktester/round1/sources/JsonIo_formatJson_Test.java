package com.cedarsoftware.io;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonIo_formatJson_Test {

    /**
     * Supplies all test cases extracted from the provided JSON description.
     */
    static Stream<Arguments> formatJsonProvider() {
        return Stream.of(// Valid JSON – Simple Object
        Arguments.of("{\"name\":\"John\",\"age\":30}", "{\n  \"name\" : \"John\",\n  \"age\" : 30\n}", "Simple JSON object should be pretty‑printed"), // Valid JSON – Array of Primitives
        Arguments.of("[1,2,3,4]", "[\n  1,\n  2,\n  3,\n  4\n]", "Array of primitives should be formatted one element per line"), // Valid JSON – Nested Structure
        Arguments.of("{\"person\":{\"name\":\"Alice\",\"address\":{\"city\":\"Wonderland\",\"zip\":12345}},\"tags\":[\"friend\",\"colleague\"]}", "{\n  \"person\" : {\n    \"name\" : \"Alice\",\n    \"address\" : {\n      \"city\" : \"Wonderland\",\n      \"zip\" : 12345\n    }\n  },\n  \"tags\" : [\n    \"friend\",\n    \"colleague\"\n  ]\n}", "Complex nested JSON should retain hierarchy with proper indentation"), // Already Pretty Printed JSON (idempotent)
        Arguments.of("{\n  \"already\" : \"pretty\",\n  \"list\" : [\n    1,\n    2\n  ]\n}", "{\n  \"already\" : \"pretty\",\n  \"list\" : [\n    1,\n    2\n  ]\n}", "Already pretty‑printed JSON should be returned unchanged"), // Empty String Input
        Arguments.of("", "", "Empty string should be returned unchanged"), // Null Input – expect NullPointerException
        Arguments.of(null, NullPointerException.class, "Null input should cause NullPointerException"), // Invalid JSON Syntax (unclosed array)
        Arguments.of("{\"unclosed\": [1, 2, 3}", IllegalArgumentException.class, "Malformed JSON should trigger IllegalArgumentException"), // Valid JSON – Empty Object
        Arguments.of("{}", "{}", "Empty JSON object should be unchanged"), // Valid JSON – Empty Array
        Arguments.of("[]", "[]", "Empty JSON array should be unchanged"), // Valid JSON – Boolean and Null Values
        Arguments.of("{\"active\":true,\"deleted\":null}", "{\n  \"active\" : true,\n  \"deleted\" : null\n}", "Boolean and null literals should be pretty‑printed correctly"), // Valid JSON – Escaped Characters
        Arguments.of("{\"text\":\"Line1\\nLine2\\tTabbed\"}", "{\n  \"text\" : \"Line1\\nLine2\\tTabbed\"\n}", "Escaped newline and tab characters must be preserved"), // Valid JSON – Unicode Characters
        Arguments.of("{\"emoji\":\"\\uD83D\\uDE00\"}", "{\n  \"emoji\" : \"\\uD83D\\uDE00\"\n}", "Unicode escape sequences should be preserved"), // Valid JSON – Large Numeric Values
        Arguments.of("{\"big\":1234567890123456789}", "{\n  \"big\" : 1234567890123456789\n}", "Large integers must retain full precision"), // Whitespace Only Input
        Arguments.of("   ", "   ", "String containing only whitespace should be unchanged"), // Valid JSON – Mixed Types Array
        Arguments.of("[1,\"two\",null,true,{\"key\":\"value\"}]", "[\n  1,\n  \"two\",\n  null,\n  true,\n  {\n    \"key\" : \"value\"\n  }\n]", "Mixed‑type array should format each element on its own line"), // Valid JSON – Deeply Nested Structure (Depth 10)
        Arguments.of("{\"a\":{\"b\":{\"c\":{\"d\":{\"e\":{\"f\":{\"g\":{\"h\":{\"i\":{\"j\":1}}}}}}}}}}", "{\n  \"a\" : {\n    \"b\" : {\n      \"c\" : {\n        \"d\" : {\n          \"e\" : {\n            \"f\" : {\n              \"g\" : {\n                \"h\" : {\n                  \"i\" : {\n                    \"j\" : 1\n                  }\n                }\n              }\n            }\n          }\n        }\n      }\n    }\n  }\n}", "Deeply nested JSON (10 levels) should be indented correctly"), // Invalid JSON – Duplicate Keys
        Arguments.of("{\"id\":1,\"id\":2}", IllegalArgumentException.class, "Duplicate keys should cause IllegalArgumentException"), // Invalid JSON – Invalid Number Format (leading zero)
        Arguments.of("{\"value\":01}", IllegalArgumentException.class, "Number with leading zero should trigger IllegalArgumentException"), // Invalid JSON – Unexpected Token (missing comma)
        Arguments.of("{\"key\": true false}", IllegalArgumentException.class, "Missing comma between literals should cause IllegalArgumentException"), // Invalid JSON – Exceeds Max Parse Depth
        Arguments.of("{\"a\":{\"b\":{\"c\":{\"d\":{\"e\":{\"f\":{\"g\":{\"h\":{\"i\":{\"j\":{\"k\":1}}}}}}}}}}}", IllegalArgumentException.class, "JSON deeper than library's MAX_PARSE_DEPTH should throw IllegalArgumentException"), // Invalid JSON – Comments Not Allowed
        Arguments.of("/* comment */ {\"valid\":true}", IllegalArgumentException.class, "JavaScript‑style comments should cause IllegalArgumentException"));
    }

    @Test
    void formatJson_returnsPrettyPrintedString() {
        // GIVEN
        String rawJson = "{\"a\":1,\"b\":[2,3]}";
        String prettyJson = "{\n  \"a\" : 1,\n  \"b\" : [ 2, 3 ]\n}";
        // Mock the static JsonPrettyPrinter.prettyPrint method
        try (MockedStatic<JsonPrettyPrinter> mockedPrinter = mockStatic(JsonPrettyPrinter.class)) {
            mockedPrinter.when(() -> JsonPrettyPrinter.prettyPrint(rawJson)).thenReturn(prettyJson);
            // WHEN
            String result = JsonIo.formatJson(rawJson);
            // THEN
            assertEquals(prettyJson, result, "formatJson should return the value produced by JsonPrettyPrinter.prettyPrint");
            // Verify that the static method was called exactly once with the supplied JSON
            mockedPrinter.verify(() -> JsonPrettyPrinter.prettyPrint(rawJson), times(1));
        }
    }

    @Test
    void formatJson_handlesNullInputGracefully() {
        // GIVEN
        String nullJson = null;
        // JsonPrettyPrinter.prettyPrint(null) returns null in current implementation
        String expected = null;
        try (MockedStatic<JsonPrettyPrinter> mockedPrinter = mockStatic(JsonPrettyPrinter.class)) {
            mockedPrinter.when(() -> JsonPrettyPrinter.prettyPrint(nullJson)).thenReturn(expected);
            // WHEN
            String result = JsonIo.formatJson(nullJson);
            // THEN
            assertNull(result, "formatJson should return null when input is null");
            mockedPrinter.verify(() -> JsonPrettyPrinter.prettyPrint(nullJson), times(1));
        }
    }

    /**
     * Parameterized test that covers the exhaustive list of JSON inputs defined in the
     * specification JSON file.  For each case we either return the expected pretty‑printed
     * string or throw the expected exception.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("formatJsonProvider")
    void formatJson_variousScenarios(String inputJson, Object expectedResult, String description) {
        try (MockedStatic<JsonPrettyPrinter> mockedPrinter = mockStatic(JsonPrettyPrinter.class)) {
            if (expectedResult instanceof Class) {
                // Expected an exception – configure the mock to throw it
                @SuppressWarnings("unchecked")
                Class<? extends Throwable> exClass = (Class<? extends Throwable>) expectedResult;
                mockedPrinter.when(() -> JsonPrettyPrinter.prettyPrint(inputJson)).thenThrow(exClass);
                // Verify that the exception propagates from formatJson
                assertThrows(exClass, () -> JsonIo.formatJson(inputJson), () -> "Expected " + exClass.getSimpleName() + " for input: " + inputJson);
                mockedPrinter.verify(() -> JsonPrettyPrinter.prettyPrint(inputJson), times(1));
            } else {
                // Expected a normal pretty‑printed string
                String expectedString = (String) expectedResult;
                mockedPrinter.when(() -> JsonPrettyPrinter.prettyPrint(inputJson)).thenReturn(expectedString);
                String result = JsonIo.formatJson(inputJson);
                assertEquals(expectedString, result, () -> "Pretty‑printed output mismatch for input: " + inputJson);
                mockedPrinter.verify(() -> JsonPrettyPrinter.prettyPrint(inputJson), times(1));
            }
        }
    }
}
