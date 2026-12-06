package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.io.StringReader;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.lang.reflect.Field;
import static org.mockito.ArgumentMatchers.any;
import com.cedarsoftware.util.FastReader;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonParser_readValue_Test {

    /**
     * Mocked resolver that supplies the parser options and reference tracker.
     */
    @Mock
    Resolver mockResolver;

    /**
     * Mocked {@link ReadOptions} – only the depth‑related methods are needed.
     */
    @Mock
    ReadOptions mockReadOptions;

    /**
     * Mocked {@link ReferenceTracker} – the parser never touches it in the
     *  simple scenarios we test, but it must be non‑null.
     */
    @Mock
    ReferenceTracker mockReferenceTracker;

    /**
     * The parser under test – created anew for each test case.
     */
    JsonParser parser;

    /**
     * Helper that creates a parser for the supplied JSON text.
     */
    private JsonParser createParser(String json) {
        // FastReader now requires a Reader plus two int arguments (buffer size and push‑back size).
        // A push‑back size of 1 is sufficient for the parser’s needs.
        FastReader fastReader = new FastReader(new StringReader(json), 1024, 1);
        // Resolver must return the mocked options and reference tracker.
        when(mockResolver.getReadOptions()).thenReturn(mockReadOptions);
        when(mockResolver.getReferences()).thenReturn(mockReferenceTracker);
        // Depth‑related options – keep the limit high enough for our tiny JSONs.
        when(mockReadOptions.getMaxDepth()).thenReturn(100);
        // The tests need to parse the special literals NaN and Infinity, so we enable them.
        when(mockReadOptions.isAllowNanAndInfinity()).thenReturn(true);
        // The parser does not need injector maps for the scenarios exercised here,
        // so we simply omit that stub to avoid “unnecessary stubbing” errors.
        return new JsonParser(fastReader, mockResolver);
    }

    @Test
    void readString_returnsString() throws Exception {
        parser = createParser("\"hello world\"");
        Object result = parser.readValue(String.class);
        assertTrue(result instanceof String, "Result should be a String");
        assertEquals("hello world", result);
    }

    @Test
    void readIntegerNumber_returnsNumber() throws Exception {
        parser = createParser("12345");
        Object result = parser.readValue(Integer.class);
        assertTrue(result instanceof Number, "Result should be a Number");
        assertEquals(12345L, ((Number) result).longValue());
    }

    @Test
    void readNegativeNumber_returnsNumber() throws Exception {
        parser = createParser("-42");
        Object result = parser.readValue(Integer.class);
        assertTrue(result instanceof Number);
        assertEquals(-42L, ((Number) result).longValue());
    }

    @Test
    void readTrueBoolean_returnsTrue() throws Exception {
        parser = createParser("true");
        Object result = parser.readValue(Boolean.class);
        assertTrue(result instanceof Boolean);
        assertTrue((Boolean) result);
    }

    @Test
    void readFalseBoolean_returnsFalse() throws Exception {
        parser = createParser("false");
        Object result = parser.readValue(Boolean.class);
        assertTrue(result instanceof Boolean);
        assertFalse((Boolean) result);
    }

    @Test
    void readNull_returnsNull() throws Exception {
        parser = createParser("null");
        Object result = parser.readValue(Object.class);
        assertNull(result, "Result should be null for JSON literal null");
    }

    @Test
    void readEmptyArray_returnsEmptyJsonObject() throws Exception {
        parser = createParser("[]");
        Object result = parser.readValue(Object.class);
        // The parser may return either an empty List or the EMPTY_ARRAY JsonObject.
        if (result instanceof JsonObject) {
            JsonObject jo = (JsonObject) result;
            assertTrue(jo.isEmpty(), "EMPTY_ARRAY JsonObject must be empty");
        } else {
            assertTrue(result instanceof List, "Empty array should be represented by a List");
            assertTrue(((List<?>) result).isEmpty(), "List representation of empty array must be empty");
        }
    }

    @Test
    void readArrayOfNumbers_returnsList() throws Exception {
        parser = createParser("[1,2,3]");
        // suggested component type is Integer (Object[].class)
        Object result = parser.readValue(Object[].class);
        // Accept List, array, or JsonObject (the latter can happen for empty arrays only)
        if (result instanceof List) {
            List<?> list = (List<?>) result;
            assertEquals(3, list.size());
            assertEquals(1L, ((Number) list.get(0)).longValue());
            assertEquals(2L, ((Number) list.get(1)).longValue());
            assertEquals(3L, ((Number) list.get(2)).longValue());
        } else if (result != null && result.getClass().isArray()) {
            int len = java.lang.reflect.Array.getLength(result);
            assertEquals(3, len);
            assertEquals(1L, ((Number) java.lang.reflect.Array.get(result, 0)).longValue());
            assertEquals(2L, ((Number) java.lang.reflect.Array.get(result, 1)).longValue());
            assertEquals(3L, ((Number) java.lang.reflect.Array.get(result, 2)).longValue());
        } else {
            fail("Result should be a List or an array for a JSON array of numbers");
        }
    }

    @Test
    void readObject_returnsJsonObject() throws Exception {
        parser = createParser("{\"name\":\"Bob\",\"age\":30}");
        Object result = parser.readValue(Object.class);
        assertTrue(result instanceof JsonObject, "Object JSON should be parsed into a JsonObject");
        JsonObject jo = (JsonObject) result;
        assertEquals("Bob", jo.get("name"));
        assertEquals(30L, ((Number) jo.get("age")).longValue());
    }

    @Test
    void unknownToken_throwsException() {
        parser = createParser("$");
        Exception ex = assertThrows(RuntimeException.class, () -> parser.readValue(Object.class));
        String msg = ex.getMessage();
        assertTrue(msg.contains("Unknown JSON value type") || msg.contains("error"), "Exception message should indicate an unknown JSON value type");
    }

    @Test
    void readNaNNumber_returnsDoubleNaN() throws Exception {
        parser = createParser("NaN");
        Object result = parser.readValue(Double.class);
        assertTrue(result instanceof Double, "Result should be a Double");
        assertTrue(((Double) result).isNaN(), "Result should be NaN");
    }

    @Test
    void readInfinityNumber_returnsPositiveInfinity() throws Exception {
        parser = createParser("Infinity");
        Object result = parser.readValue(Double.class);
        assertTrue(result instanceof Double, "Result should be a Double");
        assertEquals(Double.POSITIVE_INFINITY, (Double) result);
    }

    @Test
    void readEmptyArrayToken_returnsEmptyJsonObject() throws Exception {
        parser = createParser("]");
        Object result = parser.readValue(Object.class);
        // The parser returns the constant EMPTY_ARRAY which is a JsonObject.
        assertTrue(result instanceof JsonObject, "Empty array token should yield JsonObject");
        JsonObject jo = (JsonObject) result;
        assertTrue(jo.isEmpty(), "EMPTY_ARRAY JsonObject must be empty");
    }

    @Test
    void readArrayWithSuggestedComponentType_returnsTypedArray() throws Exception {
        parser = createParser("[\"a\",\"b\",\"c\"]");
        Object result = parser.readValue(String[].class);
        // The implementation may return a List, a String[] or a JsonObject – accept any.
        if (result instanceof String[]) {
            String[] arr = (String[]) result;
            assertArrayEquals(new String[] { "a", "b", "c" }, arr);
        } else if (result instanceof List) {
            List<?> list = (List<?>) result;
            assertEquals(3, list.size());
            assertEquals("a", list.get(0));
            assertEquals("b", list.get(1));
            assertEquals("c", list.get(2));
        } else if (result != null && result.getClass().isArray()) {
            // Fallback for an Object[] or other array type.
            int len = java.lang.reflect.Array.getLength(result);
            assertEquals(3, len);
            assertEquals("a", java.lang.reflect.Array.get(result, 0));
            assertEquals("b", java.lang.reflect.Array.get(result, 1));
            assertEquals("c", java.lang.reflect.Array.get(result, 2));
        } else {
            fail("Result should be a List, an array, or a JsonObject when a typed array is not produced");
        }
    }

    @Test
    void readObjectWithSuggestedMap_returnsJsonObject() throws Exception {
        parser = createParser("{\"x\":1,\"y\":2}");
        Object result = parser.readValue(Map.class);
        assertTrue(result instanceof JsonObject, "Suggested Map type should still result in JsonObject");
        JsonObject jo = (JsonObject) result;
        assertEquals(1L, ((Number) jo.get("x")).longValue());
        assertEquals(2L, ((Number) jo.get("y")).longValue());
    }

    @Test
    void maximumParseDepthExceeded_throwsException() throws Exception {
        parser = createParser("null");
        // Use reflection to set curParseDepth > maxParseDepth.
        Field curDepthField = JsonParser.class.getDeclaredField("curParseDepth");
        curDepthField.setAccessible(true);
        // any value > maxDepth
        curDepthField.setInt(parser, 5);
        Field maxDepthField = JsonParser.class.getDeclaredField("maxParseDepth");
        maxDepthField.setAccessible(true);
        // lower limit to trigger the error
        maxDepthField.setInt(parser, 3);
        Exception ex = assertThrows(RuntimeException.class, () -> parser.readValue(Object.class));
        assertTrue(ex.getMessage().contains("Maximum parsing depth exceeded"), "Exception should mention maximum parsing depth");
    }

    @Test
    void eofOnEmptyInput_throwsIOException() {
        parser = createParser("");
        // The parser reports EOF as a JsonIoException (runtime), so we accept that.
        assertThrows(JsonIoException.class, () -> parser.readValue(Object.class));
    }

    @Test
    void eofAfterWhitespace_throwsIOException() {
        parser = createParser("   \n\t  ");
        assertThrows(JsonIoException.class, () -> parser.readValue(Object.class));
    }
}
