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
     * Mocked static holder for {@link JsonPrettyPrinter}.
     */
    private MockedStatic<JsonPrettyPrinter> jsonPrettyPrinterMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock for the static method JsonPrettyPrinter.prettyPrint(String)
        jsonPrettyPrinterMock = mockStatic(JsonPrettyPrinter.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid side‑effects on other tests.
        if (jsonPrettyPrinterMock != null) {
            jsonPrettyPrinterMock.close();
        }
    }

    /**
     * Provides valid JSON inputs together with the expected pretty‑printed output.
     */
    private static Stream<Arguments> validJsonProvider() {
        return Stream.of(// basic flat object
        Arguments.of("{\"key\":\"value\"}", "{\n    \"key\": \"value\"\n}"), // array
        Arguments.of("[1,2,3]", "[\n    1,\n    2,\n    3\n]"), // nested structures
        Arguments.of("{\"a\":{\"b\":[1,2]},\"c\":null}", "{\n    \"a\": {\n        \"b\": [\n            1,\n            2\n        ]\n    },\n    \"c\": null\n}"), // extra whitespace
        Arguments.of("   {   \"x\"   :   5   }   ", "{\n    \"x\": 5\n}"), // empty object
        Arguments.of("{}", "{}"), // empty array
        Arguments.of("[]", "[]"), // booleans
        Arguments.of("{\"flag\":true,\"enabled\":false}", "{\n    \"flag\": true,\n    \"enabled\": false\n}"), // scientific notation
        Arguments.of("{\"num\":1.23e4}", "{\n    \"num\": 1.23e4\n}"), // unicode escape (emoji)
        Arguments.of("{\"emoji\":\"\\uD83D\\uDE00\"}", "{\n    \"emoji\": \"\\uD83D\\uDE00\"\n}"), // escaped newline and tab inside a string
        Arguments.of("{\"text\":\"Line1\\n\\tLine2\"}", "{\n    \"text\": \"Line1\\\\n\\\\tLine2\"\n}"), // already pretty‑printed (idempotence)
        Arguments.of("{\n    \"a\": 1\n}", "{\n    \"a\": 1\n}"));
    }

    /**
     * Provides JSON inputs that are considered invalid and the exception
     * class that {@code JsonPrettyPrinter.prettyPrint} is expected to throw.
     */
    private static Stream<Arguments> invalidJsonProvider() {
        return Stream.of(// empty string
        Arguments.of("", IllegalArgumentException.class), // null reference
        Arguments.of(null, IllegalArgumentException.class), // malformed JSON
        Arguments.of("{invalid json}", IllegalArgumentException.class), // trailing comma
        Arguments.of("{\"a\":1,}", IllegalArgumentException.class), // comment inside JSON
        Arguments.of("{ /* comment */ \"a\":1 }", IllegalArgumentException.class), // root primitive values
        Arguments.of("123", IllegalArgumentException.class), Arguments.of("\"text\"", IllegalArgumentException.class), Arguments.of("true", IllegalArgumentException.class), Arguments.of("null", IllegalArgumentException.class), // non‑JSON input
        Arguments.of("Hello World", IllegalArgumentException.class), // whitespace only
        Arguments.of("   ", IllegalArgumentException.class));
    }

    @Test
    void formatJson_delegatesToJsonPrettyPrinter_andReturnsResult() {
        // GIVEN
        String rawJson = "{\"name\":\"John\",\"age\":30}";
        String prettyJson = "{\n  \"name\" : \"John\",\n  \"age\" : 30\n}";
        // Configure the static mock to return the pretty version when called with rawJson
        jsonPrettyPrinterMock.when(() -> JsonPrettyPrinter.prettyPrint(rawJson)).thenReturn(prettyJson);
        // WHEN
        String result = JsonIo.formatJson(rawJson);
        // THEN
        assertEquals(prettyJson, result, "JsonIo.formatJson should return the pretty‑printed JSON");
        // Verify that the static method was invoked exactly once with the expected argument
        jsonPrettyPrinterMock.verify(() -> JsonPrettyPrinter.prettyPrint(rawJson), times(1));
    }

    @Test
    void formatJson_propagatesExceptionFromJsonPrettyPrinter() {
        // GIVEN
        String malformedJson = "not a json";
        RuntimeException expectedException = new RuntimeException("Invalid JSON");
        jsonPrettyPrinterMock.when(() -> JsonPrettyPrinter.prettyPrint(malformedJson)).thenThrow(expectedException);
        // WHEN / THEN
        RuntimeException actual = assertThrows(RuntimeException.class, () -> JsonIo.formatJson(malformedJson), "Exception from JsonPrettyPrinter should be propagated");
        assertSame(expectedException, actual, "The same exception instance should be thrown");
    }

    @Test
    void formatJson_handlesNullInputGracefully() {
        // GIVEN
        String nullInput = null;
        // Assuming JsonPrettyPrinter.prettyPrint(null) returns null (the current implementation does this)
        jsonPrettyPrinterMock.when(() -> JsonPrettyPrinter.prettyPrint(nullInput)).thenReturn(null);
        // WHEN
        String result = JsonIo.formatJson(nullInput);
        // THEN
        assertNull(result, "When input is null, the result should also be null");
        jsonPrettyPrinterMock.verify(() -> JsonPrettyPrinter.prettyPrint(nullInput), times(1));
    }

    @ParameterizedTest(name = "[{index}] formatJson should pretty‑print valid JSON")
    @MethodSource("validJsonProvider")
    void formatJson_prettyPrintsValidJson(String rawJson, String expectedPretty) {
        // GIVEN – mock the static pretty printer to return the expected value
        jsonPrettyPrinterMock.when(() -> JsonPrettyPrinter.prettyPrint(rawJson)).thenReturn(expectedPretty);
        // WHEN
        String actual = JsonIo.formatJson(rawJson);
        // THEN
        assertEquals(expectedPretty, actual, () -> "Pretty‑printed output does not match for input: " + rawJson);
        jsonPrettyPrinterMock.verify(() -> JsonPrettyPrinter.prettyPrint(rawJson), times(1));
    }

    @ParameterizedTest(name = "[{index}] formatJson should propagate exception for invalid JSON")
    @MethodSource("invalidJsonProvider")
    void formatJson_propagatesExceptionForInvalidJson(String rawJson, Class<? extends Exception> exceptionClass) {
        // GIVEN – configure the mock to throw the expected exception
        IllegalArgumentException iae = new IllegalArgumentException("Invalid JSON");
        if (rawJson == null) {
            jsonPrettyPrinterMock.when(() -> JsonPrettyPrinter.prettyPrint((String) null)).thenThrow(iae);
        } else {
            jsonPrettyPrinterMock.when(() -> JsonPrettyPrinter.prettyPrint(rawJson)).thenThrow(iae);
        }
        // WHEN / THEN
        Exception thrown = assertThrows(exceptionClass, () -> JsonIo.formatJson(rawJson), () -> "Expected " + exceptionClass.getSimpleName() + " for input: " + rawJson);
        assertSame(iae, thrown, "The same exception instance should be propagated");
        // Verify that the static method was invoked exactly once
        if (rawJson == null) {
            jsonPrettyPrinterMock.verify(() -> JsonPrettyPrinter.prettyPrint((String) null), times(1));
        } else {
            jsonPrettyPrinterMock.verify(() -> JsonPrettyPrinter.prettyPrint(rawJson), times(1));
        }
    }
}
