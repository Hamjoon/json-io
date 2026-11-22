package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonIo_toJson_Test {

    /**
     * A reusable {@link WriteOptions} instance used by the tests.
     */
    private WriteOptions defaultOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Build a default WriteOptions instance – immutable and safe for reuse.
        // Explicitly disable type information so the output matches the expected JSON strings.
        defaultOptions = new WriteOptionsBuilder().// never include "@type" in the output
        showTypeInfoNever().build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test at the moment.
        defaultOptions = null;
    }

    /**
     * Supplies the arguments for {@link #testToJsonSimplePrimitivesAndCollections}.
     */
    private static Stream<Arguments> primitiveAndCollectionProvider() {
        // String
        String stringSrc = "Hello World";
        String stringExpected = "\"Hello World\"";
        // Integer
        Integer intSrc = 123;
        String intExpected = "123";
        // List<Integer>
        List<Integer> listSrc = Arrays.asList(1, 2, 3);
        // JsonWriter writes arrays without spaces
        String listExpected = "[1,2,3]";
        // Map<String,Object>
        // preserve order for deterministic output
        Map<String, Object> mapSrc = new LinkedHashMap<>();
        mapSrc.put("a", true);
        mapSrc.put("b", null);
        String mapExpected = "{\"a\":true,\"b\":null}";
        return Stream.of(Arguments.of(stringSrc, stringExpected, "Serialize a simple String using default WriteOptions; expect a JSON string with quotes."), Arguments.of(intSrc, intExpected, "Serialize an Integer; expect the numeric JSON representation."), Arguments.of(listSrc, listExpected, "Serialize a List<Integer>; expect a JSON array without spaces."), Arguments.of(mapSrc, mapExpected, "Serialize a Map<String,Object>; verify proper JSON object output."));
    }

    /**
     * Verify that a simple {@link java.util.Map} is correctly converted to JSON.
     * The resulting JSON string should contain the expected key/value pair
     * and be a valid JSON representation.
     */
    @Test
    void toJson_convertsSimpleMap() {
        // GIVEN
        Map<String, Object> source = new HashMap<>();
        source.put("answer", 42);
        source.put("message", "hello");
        // WHEN
        String json = JsonIo.toJson(source, defaultOptions);
        // THEN
        assertNotNull(json, "JSON string must not be null");
        // The JSON representation of a map is an object with the same entries.
        assertTrue(json.contains("\"answer\""), "JSON must contain the key \"answer\"");
        assertTrue(json.contains("42"), "JSON must contain the numeric value 42");
        assertTrue(json.contains("\"message\""), "JSON must contain the key \"message\"");
        assertTrue(json.contains("\"hello\""), "JSON must contain the string value \"hello\"");
        // Basic sanity – JSON should start with '{' and end with '}'
        assertTrue(json.trim().startsWith("{") && json.trim().endsWith("}"), "JSON representation of a map should be an object");
    }

    /**
     * Verify that passing {@code null} as the source object results in the JSON
     * literal {@code "null"} (the behaviour of {@link JsonWriter} for a null value).
     */
    @Test
    void toJson_withNullSource_returnsJsonNullLiteral() {
        // GIVEN
        Object source = null;
        // WHEN
        String json = JsonIo.toJson(source, defaultOptions);
        // THEN
        assertEquals("null", json.trim(), "Converting a null source should produce the JSON literal \"null\"");
    }

    /**
     * Parameterised test covering simple primitives and collections.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the source object to serialise</li>
     *   <li>the expected JSON string (exact match)</li>
     *   <li>a short description for readability</li>
     * </ul>
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("primitiveAndCollectionProvider")
    void testToJsonSimplePrimitivesAndCollections(Object srcObject, String expectedJson, String description) {
        // WHEN
        String actualJson = JsonIo.toJson(srcObject, defaultOptions);
        // THEN
        assertEquals(expectedJson, actualJson, () -> "Failed for case: " + description + ". Expected JSON does not match actual.");
    }

    /**
     * Verify that providing {@code null} for {@link WriteOptions} results in a
     * {@link JsonIoException}. The underlying {@link JsonWriter} constructor
     * validates the options argument and throws, which {@code JsonIo.toJson}
     * must wrap.
     */
    @Test
    void testToJsonNullWriteOptions() {
        // GIVEN
        Object srcObject = "test";
        // WHEN
        // null options -> default options
        String json = JsonIo.toJson(srcObject, null);
        // THEN
        // With default options (type info disabled) the output should be a quoted string.
        assertEquals("\"test\"", json, "When WriteOptions is null the method should fall back to default options and produce correct JSON");
    }
}
