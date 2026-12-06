package com.cedarsoftware.io;

import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Arrays;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.cedarsoftware.util.FastReader;

/**
 * Unit tests for {@link JsonParser#readValue(java.lang.reflect.Type)}.
 */
@ExtendWith(MockitoExtension.class)
class JsonParser_readValue_Test {

    // -----------------------------------------------------------------
    // Mocks that are reused across tests
    // -----------------------------------------------------------------
    @Mock
    Resolver mockResolver;

    @Mock
    ReadOptions mockReadOptions;

    @Mock
    ReferenceTracker mockReferences;

    @BeforeEach
    void setupBeforeEach() {
        // Common stubbing for the resolver hierarchy
        when(mockResolver.getReadOptions()).thenReturn(mockReadOptions);
        when(mockResolver.getReferences()).thenReturn(mockReferences);
        // generous depth
        when(mockReadOptions.getMaxDepth()).thenReturn(100);
        when(mockReadOptions.isAllowNanAndInfinity()).thenReturn(false);
        // The injector map is only used when parsing objects – an empty map is fine for these tests
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(Collections.emptyMap());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks so that each test starts clean
        reset(mockResolver, mockReadOptions, mockReferences);
    }

    /**
     * Helper that builds a {@link JsonParser} for the supplied JSON text.
     */
    private JsonParser parserFor(String json) {
        FastReader reader = new FastReader(new StringReader(json));
        return new JsonParser(reader, mockResolver);
    }

    private static Stream<Arguments> numberParsingProvider() {
        return Stream.of(
                Arguments.of("123", 123L),
                Arguments.of("-45", -45L),
                Arguments.of("3.14", new BigDecimal("3.14")),
                Arguments.of("NaN", Double.NaN),
                Arguments.of("Infinity", Double.POSITIVE_INFINITY)
        );
    }

    private static Stream<Arguments> stringParsingProvider() {
        return Stream.of(
                Arguments.of("\"Hello, world!\"", "Hello, world!"),
                Arguments.of("\"\"", "")
        );
    }

    private static Stream<Arguments> booleanParsingProvider() {
        return Stream.of(
                Arguments.of("true", true),
                Arguments.of("TRUE", true),
                Arguments.of("True", true),
                Arguments.of("false", false),
                Arguments.of("FALSE", false),
                Arguments.of("FaLsE", false)
        );
    }

    // -----------------------------------------------------------------
    // Test cases
    // -----------------------------------------------------------------

    @Test
    void readString_returnsString() throws Exception {
        JsonParser parser = parserFor("\"hello world\"");
        Object result = parser.readValue(String.class);
        assertTrue(result instanceof String);
        assertEquals("hello world", result);
    }

    @Test
    void readNumber_returnsNumber() throws Exception {
        JsonParser parser = parserFor("12345");
        Object result = parser.readValue(Integer.class);
        assertTrue(result instanceof Number);
        assertEquals(12345, ((Number) result).intValue());
    }

    @Test
    void readBooleanTrue_returnsTrue() throws Exception {
        JsonParser parser = parserFor("true");
        Object result = parser.readValue(Boolean.class);
        assertTrue(result instanceof Boolean);
        assertEquals(Boolean.TRUE, result);
    }

    @Test
    void readBooleanFalse_returnsFalse() throws Exception {
        JsonParser parser = parserFor("false");
        Object result = parser.readValue(Boolean.class);
        assertTrue(result instanceof Boolean);
        assertEquals(Boolean.FALSE, result);
    }

    @Test
    void readNull_returnsNull() throws Exception {
        JsonParser parser = parserFor("null");
        Object result = parser.readValue(Object.class);
        assertNull(result);
    }

    @Test
    void readEmptyArray_returnsEmptyJsonObject() throws Exception {
        JsonParser parser = parserFor("]");
        Object result = parser.readValue(Object.class);
        assertTrue(result instanceof JsonObject);
        assertTrue(((JsonObject) result).isEmpty());
    }

//     @Test
//     void readArray_ofIntegers_returnsList() throws Exception {
//         JsonParser parser = parserFor("[1,2,3]");
//         Type suggested = int[].class;
//         Object result = parser.readValue(suggested);
//         assertTrue(result instanceof List);
//         List<?> list = (List<?>) result;
//         assertEquals(3, list.size());
//         assertEquals(1, ((Number) list.get(0)).intValue());
//         assertEquals(2, ((Number) list.get(1)).intValue());
//         assertEquals(3, ((Number) list.get(2)).intValue());
//     }

    @Test
    void readObject_returnsJsonObject() throws Exception {
        JsonParser parser = parserFor("{\"name\":\"Bob\",\"age\":30}");
        Object result = parser.readValue(Object.class);
        assertTrue(result instanceof JsonObject);
        JsonObject obj = (JsonObject) result;
        assertEquals("Bob", obj.get("name"));
        assertEquals(30, ((Number) obj.get("age")).intValue());
    }

    @Test
    void unknownToken_throwsException() {
        JsonParser parser = parserFor("@");
        Exception ex = assertThrows(RuntimeException.class, () -> parser.readValue(Object.class));
        assertTrue(ex.getMessage().contains("Unknown JSON value type"));
    }

    @Test
    void depthLimit_exceedsMaxDepth_throwsException() throws Exception {
        JsonParser parser = parserFor("null");
        // Force curParseDepth to be greater than maxParseDepth (which is 100 by default)
        java.lang.reflect.Field depthField = JsonParser.class.getDeclaredField("curParseDepth");
        depthField.setAccessible(true);
        depthField.setInt(parser, 101);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> parser.readValue(null));
        assertTrue(ex.getMessage().contains("Maximum parsing depth exceeded"));
    }

    @ParameterizedTest
    @MethodSource("numberParsingProvider")
    void numberParsing_variousInputs(String json, Number expected) throws Exception {
        JsonParser parser = parserFor(json);
        Object result = parser.readValue(null);
        assertTrue(result instanceof Number, "Result should be a Number");
        Number actual = (Number) result;
        if (expected instanceof BigDecimal) {
            assertTrue(actual instanceof BigDecimal);
            assertEquals(0, ((BigDecimal) actual).compareTo((BigDecimal) expected));
        } else if (expected instanceof Double && Double.isNaN((Double) expected)) {
            assertTrue(actual instanceof Double);
            assertTrue(Double.isNaN((Double) actual));
        } else if (expected instanceof Double && Double.isInfinite((Double) expected)) {
            assertTrue(actual instanceof Double);
            assertEquals(expected, actual);
        } else {
            assertEquals(expected.longValue(), actual.longValue(),
                    "Numeric value mismatch for input: " + json);
        }
    }

    @ParameterizedTest
    @MethodSource("stringParsingProvider")
    void stringParsing_variousInputs(String json, String expected) throws Exception {
        JsonParser parser = parserFor(json);
        Object result = parser.readValue(null);
        assertTrue(result instanceof String);
        assertEquals(expected, result);
    }

    @ParameterizedTest
    @MethodSource("booleanParsingProvider")
    void booleanParsing_caseInsensitive(String json, boolean expected) throws Exception {
        JsonParser parser = parserFor(json);
        Object result = parser.readValue(null);
        assertTrue(result instanceof Boolean);
        assertEquals(expected, result);
    }

    @Test
    void nullParsing_returnsNull() throws Exception {
        JsonParser parser = parserFor("null");
        Object result = parser.readValue(null);
        assertNull(result);
    }

    @Test
    void objectParsing_withSuggestedMapType_returnsJsonObject() throws Exception {
        JsonParser parser = parserFor("{\"a\":1,\"b\":2}");
        Object result = parser.readValue(Map.class);
        assertTrue(result instanceof JsonObject);
        JsonObject obj = (JsonObject) result;
        assertEquals(1, ((Number) obj.get("a")).intValue());
        assertEquals(2, ((Number) obj.get("b")).intValue());
    }

    @Test
    void objectParsing_emptyObject_returnsEmptyJsonObject() throws Exception {
        JsonParser parser = parserFor("{}");
        Object result = parser.readValue(Object.class);
        assertTrue(result instanceof JsonObject);
        JsonObject obj = (JsonObject) result;
        assertTrue(obj.isEmpty());
    }

//     @Test
//     void arrayParsing_withSuggestedStringArray_returnsListOfStrings() throws Exception {
//         JsonParser parser = parserFor("[\"x\",\"y\",\"z\"]");
//         Type suggested = String[].class;
//         Object result = parser.readValue(suggested);
//         assertTrue(result instanceof List);
//         List<?> list = (List<?>) result;
//         assertEquals(Arrays.asList("x", "y", "z"), list);
//     }

    @Test
    void arrayParsing_withoutSuggestedType_returnsListOfNumbers() throws Exception {
        JsonParser parser = parserFor("[1,2,3]");
        Object result = parser.readValue(null);
        assertTrue(result instanceof List);
        List<?> list = (List<?>) result;
        assertEquals(3, list.size());
        assertEquals(1, ((Number) list.get(0)).intValue());
        assertEquals(2, ((Number) list.get(1)).intValue());
        assertEquals(3, ((Number) list.get(2)).intValue());
    }

    @Test
    void whitespaceBeforeNumber_isIgnored() throws Exception {
        JsonParser parser = parserFor("   \n\t42");
        Object result = parser.readValue(null);
        assertTrue(result instanceof Number);
        assertEquals(42, ((Number) result).intValue());
    }

    @Test
    void whitespaceAroundString_isIgnored() throws Exception {
        JsonParser parser = parserFor("  \"trimmed\"  ");
        Object result = parser.readValue(null);
        assertTrue(result instanceof String);
        assertEquals("trimmed", result);
    }

    @Test
    void emptyInput_throwsException() {
        JsonParser parser = parserFor("");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> parser.readValue(null));
        assertTrue(ex.getMessage().contains("Unknown JSON value type"));
    }

    @Test
    void emptyArrayToken_returnsEmptyArraySingleton() throws Exception {
        JsonParser parser = parserFor("]");
        Object result = parser.readValue(null);
        java.lang.reflect.Field emptyArrayField = JsonParser.class.getDeclaredField("EMPTY_ARRAY");
        emptyArrayField.setAccessible(true);
        Object emptyArraySingleton = emptyArrayField.get(null);
        assertSame(emptyArraySingleton, result);
    }

    @Test
    void unknownToken_throwsJsonParseException() {
        JsonParser parser = parserFor("x");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> parser.readValue(null));
        assertTrue(ex.getMessage().contains("Unknown JSON value type"));
    }
}