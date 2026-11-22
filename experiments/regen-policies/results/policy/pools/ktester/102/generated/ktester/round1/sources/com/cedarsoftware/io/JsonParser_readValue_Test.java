package com.cedarsoftware.io;

import com.cedarsoftware.util.FastReader;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.Type;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.Reader;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Stream;
import com.cedarsoftware.util.convert.Converter;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class JsonParser_readValue_Test {

    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferences;

    @Mock
    private Converter mockConverter;

    // concrete resolver built from the mocked collaborators
    private Resolver resolver;

    private static class NumberTestCase {

        final String json;

        final Class<?> suggested;

        final Number expected;

        NumberTestCase(String json, Class<?> suggested, Number expected) {
            this.json = json;
            this.suggested = suggested;
            this.expected = expected;
        }
    }

    /**
     * Minimal exception class required for the test suite.
     * The real JsonParser in the library throws this exception; it is defined here
     * to satisfy compilation when the library version does not provide it.
     */
    class JsonParserException extends IOException {

        public JsonParserException(String message) {
            super(message);
        }

        public JsonParserException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mocked ReadOptions – the parser only queries max depth and the
        // nan/infinity flag.
        when(mockReadOptions.getMaxDepth()).thenReturn(100);
        when(mockReadOptions.isAllowNanAndInfinity()).thenReturn(true);
        // Resolve creates a concrete (but essentially inert) instance.
//         resolver = new Resolver(mockReadOptions, mockReferences, mockConverter) {

            @Override
            public Object resolveArray(Type type, List<Object> list) {
                // For the purposes of these tests we simply return the list itself.
                return list;
            }

            // The Resolver abstract class also requires a traverseArray implementation.
            @Override
            public void traverseArray(JsonObject array) {
                // No special processing needed for the tests – nothing to do.
            }
        };
    }

    /* --------------------------------------------------------------------- */
    private JsonParser parserFor(String json) throws IOException {
        // FastReader constructor: FastReader(Reader r, int bufferSize, int pushbackSize)
        FastReader fastReader = new FastReader(new StringReader(json), 8192, 64);
        return new JsonParser(fastReader, resolver);
    }

    /**
     * Number Parsing – double and BigDecimal **
     */
    private static Stream<NumberTestCase> numberProvider() {
        return Stream.of(new NumberTestCase("-12.34", Double.class, -12.34), new NumberTestCase("12345678901234567890", BigDecimal.class, new BigDecimal("12345678901234567890")));
    }

    @Test
    void readValue_string() throws IOException {
        JsonParser parser = parserFor("\"Hello, world!\"");
        Object result = parser.readValue(Object.class);
        assertTrue(result instanceof String);
        assertEquals("Hello, world!", result);
    }

    @Test
    void readValue_number_integer() throws IOException {
        JsonParser parser = parserFor("12345");
        Object result = parser.readValue(Object.class);
        assertTrue(result instanceof Number);
        assertEquals(12345, ((Number) result).intValue());
    }

    @Test
    void readValue_number_negative() throws IOException {
        JsonParser parser = parserFor("-42");
        Object result = parser.readValue(Object.class);
        assertTrue(result instanceof Number);
        assertEquals(-42, ((Number) result).intValue());
    }

    @Test
    void readValue_boolean_true() throws IOException {
        JsonParser parser = parserFor("true");
        Object result = parser.readValue(Object.class);
        assertTrue(result instanceof Boolean);
        assertEquals(Boolean.TRUE, result);
    }

    @Test
    void readValue_boolean_false() throws IOException {
        JsonParser parser = parserFor("false");
        Object result = parser.readValue(Object.class);
        assertTrue(result instanceof Boolean);
        assertEquals(Boolean.FALSE, result);
    }

    @Test
    void readValue_null() throws IOException {
        JsonParser parser = parserFor("null");
        Object result = parser.readValue(Object.class);
        assertNull(result);
    }

    @Test
    void readValue_emptyObject() throws IOException {
        JsonParser parser = parserFor("{}");
        Object result = parser.readValue(Object.class);
        assertTrue(result instanceof JsonObject);
        JsonObject jo = (JsonObject) result;
        // An empty JsonObject reports a size of zero.
        assertEquals(0, jo.size());
    }

    @Test
    void readValue_objectWithOneField() throws IOException {
        JsonParser parser = parserFor("{\"name\":\"Bob\"}");
        Object result = parser.readValue(Object.class);
        assertTrue(result instanceof JsonObject);
        JsonObject jo = (JsonObject) result;
        assertEquals(1, jo.size());
        assertEquals("Bob", jo.get("name"));
    }

    @Test
    void readValue_arrayOfNumbers() throws IOException {
        JsonParser parser = parserFor("[1,2,3]");
        Object result = parser.readValue(Object.class);
        assertTrue(result instanceof List);
        @SuppressWarnings("unchecked")
        List<Number> list = (List<Number>) result;
        assertEquals(Arrays.asList(1, 2, 3), list);
    }

    /**
     * Depth Check **
     */
    @Test
    void readValue_exceedsMaxDepth_throwsException() throws Exception {
        JsonParser parser = parserFor("123");
        // Force curParseDepth > maxParseDepth via reflection
        Field depthField = JsonParser.class.getDeclaredField("curParseDepth");
        depthField.setAccessible(true);
        // maxDepth is 100 (mocked)
        depthField.setInt(parser, 101);
        JsonParserException ex = assertThrows(JsonParserException.class, () -> parser.readValue(Object.class));
        assertTrue(ex.getMessage().contains("Maximum parsing depth exceeded"));
    }

    @ParameterizedTest
    @MethodSource("numberProvider")
    void readValue_number_various(NumberTestCase tc) throws IOException {
        JsonParser parser = parserFor(tc.json);
        Object result = parser.readValue(tc.suggested);
        assertTrue(result instanceof Number);
        if (tc.expected instanceof Double) {
            assertEquals((Double) tc.expected, ((Number) result).doubleValue(), 1e-12);
        } else if (tc.expected instanceof BigDecimal) {
            assertTrue(result instanceof BigDecimal);
            assertEquals(0, ((BigDecimal) result).compareTo((BigDecimal) tc.expected));
        } else {
            fail("Unexpected expected type");
        }
    }

    /**
     * String Parsing – escaped characters **
     */
    @Test
    void readValue_stringWithEscapedNewline() throws IOException {
        JsonParser parser = parserFor("\"Line\\nBreak\"");
        Object result = parser.readValue(String.class);
        assertTrue(result instanceof String);
        assertEquals("Line\nBreak", result);
    }

    /**
     * Boolean Parsing – case‑insensitive tokens **
     */
    @Test
    void readValue_boolean_falseUppercaseF() throws IOException {
        JsonParser parser = parserFor("F");
        Object result = parser.readValue(Boolean.class);
        assertTrue(result instanceof Boolean);
        assertEquals(Boolean.FALSE, result);
    }

    /**
     * Null Parsing – case‑insensitive token **
     */
    @Test
    void readValue_nullUppercase() throws IOException {
        JsonParser parser = parserFor("NULL");
        Object result = parser.readValue(Object.class);
        assertNull(result);
    }

    /**
     * Object Parsing – multiple entries **
     */
    @Test
    void readValue_objectWithTwoFields() throws IOException {
        JsonParser parser = parserFor("{\"key1\":\"value1\",\"key2\":123}");
        Object result = parser.readValue(Map.class);
        assertTrue(result instanceof JsonObject);
        JsonObject jo = (JsonObject) result;
        assertEquals(2, jo.size());
        assertEquals("value1", jo.get("key1"));
        assertEquals(123, ((Number) jo.get("key2")).intValue());
    }

    /**
     * Array Parsing – suggested type is array **
     */
    @Test
    void readValue_arraySuggestedAsStringArray() throws IOException {
        JsonParser parser = parserFor("[\"a\",\"b\",\"c\"]");
        Object result = parser.readValue(String[].class);
        assertTrue(result instanceof List);
        @SuppressWarnings("unchecked")
        List<String> list = (List<String>) result;
        assertEquals(Arrays.asList("a", "b", "c"), list);
    }

    /**
     * Array Parsing – suggested type is generic List<Integer> **
     */
    @Test
    void readValue_arraySuggestedAsListInteger() throws IOException {
        JsonParser parser = parserFor("[1,2,3]");
        // Due to type erasure we pass List.class; the parser will still produce a List
        Object result = parser.readValue(List.class);
        assertTrue(result instanceof List);
        @SuppressWarnings("unchecked")
        List<Number> list = (List<Number>) result;
        assertEquals(Arrays.asList(1, 2, 3), list);
    }

    /**
     * Empty Array Parsing – solitary ']' token **
     */
    @Test
    void readValue_emptyArrayToken() throws IOException, NoSuchFieldException, IllegalAccessException {
        JsonParser parser = parserFor("]");
        Object result = parser.readValue(Object.class);
        // Access the private static EMPTY_ARRAY field for identity comparison
        Field emptyArrayField = JsonParser.class.getDeclaredField("EMPTY_ARRAY");
        emptyArrayField.setAccessible(true);
        JsonObject expectedEmpty = (JsonObject) emptyArrayField.get(null);
        assertSame(expectedEmpty, result);
        assertEquals(0, ((JsonObject) result).size());
    }

    /**
     * Whitespace Handling – leading whitespace is ignored **
     */
    @Test
    void readValue_whitespaceBeforeValue() throws IOException {
        JsonParser parser = parserFor(" \n\t  \"trimmed\"");
        Object result = parser.readValue(String.class);
        assertTrue(result instanceof String);
        assertEquals("trimmed", result);
    }

    /**
     * Unknown Token Error **
     */
    @Test
    void readValue_unknownToken_throwsException() throws IOException {
        JsonParser parser = parserFor("@");
        JsonParserException ex = assertThrows(JsonParserException.class, () -> parser.readValue(Object.class));
        assertTrue(ex.getMessage().contains("Unknown JSON value type"));
    }

    /**
     * IOException Propagation – skipWhitespaceRead throws **
     */
    @Test
    void readValue_skipWhitespaceThrowsIOException() throws Exception {
        // Mock FastReader to throw IOException on the first read()
        FastReader mockReader = mock(FastReader.class);
        when(mockReader.read()).thenThrow(new IOException("simulated I/O error"));
        JsonParser parser = new JsonParser(mockReader, resolver);
        IOException ex = assertThrows(IOException.class, () -> parser.readValue(Object.class));
        assertEquals("simulated I/O error", ex.getMessage());
    }

    /**
     * IOException Propagation – malformed number triggers IOException **
     */
    @Test
    void readValue_malformedNumber_throwsIOException() {
        JsonParser parser;
        try {
            parser = parserFor("1.2.3");
        } catch (IOException e) {
            fail("Setup failed", e);
            return;
        }
        IOException ex = assertThrows(IOException.class, () -> parser.readValue(Object.class));
        assertTrue(ex.getMessage().toLowerCase().contains("number"));
    }

    /**
     * IOException Propagation – unterminated string **
     */
    @Test
    void readValue_unterminatedString_throwsIOException() {
        JsonParser parser;
        try {
            parser = parserFor("\"unterminated");
        } catch (IOException e) {
            fail("Setup failed", e);
            return;
        }
        IOException ex = assertThrows(IOException.class, () -> parser.readValue(String.class));
        assertTrue(ex.getMessage().toLowerCase().contains("string"));
    }

    /**
     * IOException Propagation – token mismatch **
     */
    @Test
    void readValue_tokenMismatch_throwsIOException() {
        JsonParser parser;
        try {
            parser = parserFor("truX");
        } catch (IOException e) {
            fail("Setup failed", e);
            return;
        }
        IOException ex = assertThrows(IOException.class, () -> parser.readValue(Boolean.class));
        assertTrue(ex.getMessage().toLowerCase().contains("true"));
    }
}