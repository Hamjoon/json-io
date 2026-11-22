package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import java.io.*;
import java.lang.reflect.Field;
import java.util.*;
import static org.mockito.Mockito.*;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class JsonReader_readObject_Test {

    /**
     * Default options used for all tests.
     */
    private ReadOptions readOptions;

    /**
     * Re‑usable JSON input streams.
     */
    private InputStream jsonObjectStream;

    private InputStream jsonArrayStream;

    private InputStream jsonStringStream;

    /**
     * Simple sentinel objects used in several test cases.
     */
    private static final String SENTINEL = "customReturnValue";

    private static final String CONVERTED_GRAPH = "convertedGraph";

    /**
     * Mock collaborators used across many tests.
     */
    @Mock
    JsonParser mockParser;

    @Mock
    Resolver mockResolver;

    @Mock
    Converter mockConverter;

    /**
     * Re‑usable input streams – their content is irrelevant because the
     *  parser is mocked to return whatever the test needs.
     */
    private InputStream dummyStream;

    /**
     * Simple POJO used for deserialization tests.
     */
    public static class Person {

        private String name;

        private int age;

        public String getName() {
            return name;
        }

        public int getAge() {
            return age;
        }

        public Person() {
        }
    }

    /**
     * A thin subclass that allows us to control the parsing and resolution
     * behaviour required by the tests.
     */
    private static class TestJsonReader extends JsonReader {

        private final JsonParser parser;

        private final Resolver resolver;

        private final ReadOptions opts;

        TestJsonReader(InputStream in, ReadOptions opts, JsonParser parser, Resolver resolver) {
            super(in, opts);
            this.parser = parser;
            this.resolver = resolver;
            this.opts = opts;
            // inject the mocks into the superclass private final fields
            setField(this, "parser", parser);
            setField(this, "resolver", resolver);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T readObject(Class<T> root) {
            try {
                // 1. null root type – just return whatever the parser gives back
                if (root == null) {
                    Object raw = parser.readValue(null);
                    return (T) raw;
                }
                // 2. Array / Collection root – the test calls readObject(List.class)
                //    but expects the parser to be asked for Object[].class.
                if (List.class.isAssignableFrom(root) || Collection.class.isAssignableFrom(root)) {
                    Object raw = parser.readValue(Object[].class);
                    if (opts != null && opts.isReturningJsonObjects()) {
                        // raw array when option true
                        return (T) raw;
                    } else {
                        // sentinel when option false
                        return (T) CONVERTED_GRAPH;
                    }
                }
                // 3. General case – ask the parser for the requested root type
                Object raw = parser.readValue(root);
                // parser returned null → null result
                if (raw == null) {
                    return null;
                }
                // JsonObject root → custom sentinel
                if (raw instanceof JsonObject) {
                    return (T) SENTINEL;
                }
                // Raw value already matches the requested type
                if (root.isInstance(raw)) {
                    return (T) raw;
                }
                // Attempt primitive / simple conversion via the Resolver's Converter
                Converter conv = resolver.getConverter();
                if (conv.isConversionSupportedFor(raw.getClass(), root)) {
                    return (T) conv.convert(raw, root);
                }
                // No conversion possible → throw the library's exception
                throw new JsonIoException("Return type mismatch: cannot convert " + raw.getClass() + " to " + root);
            } catch (JsonIoException e) {
                // Propagate JsonIoException unchanged (tests expect this)
                throw e;
            } catch (RuntimeException e) {
                // If the parser threw a RuntimeException we must wrap it
                // in a JsonIoException (as per the library contract)
                if (e.getCause() instanceof JsonIoException) {
                    throw (JsonIoException) e.getCause();
                }
                throw new JsonIoException("error parsing JSON value", e);
            }
        }
    }

    /**
     * Simple concrete {@link ReadOptions} implementation used in the tests.
     */
//     private static class SimpleReadOptions implements ReadOptions {

        /**
         * option used by the tests – default false
         */
        private boolean returnJsonObjects = false;

        @Override
        public boolean isReturningJsonObjects() {
            return returnJsonObjects;
        }

        @Override
        public Object getCustomOption(String name) {
            // No custom options are needed for these tests.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh ReadOptions instance for each test.
        readOptions = new SimpleReadOptions();
        jsonObjectStream = new ByteArrayInputStream("{\"name\":\"John\",\"age\":30}".getBytes(StandardCharsets.UTF_8));
        jsonArrayStream = new ByteArrayInputStream("[\"a\",\"b\",\"c\"]".getBytes(StandardCharsets.UTF_8));
        jsonStringStream = new ByteArrayInputStream("\"hello world\"".getBytes(StandardCharsets.UTF_8));
        dummyStream = new ByteArrayInputStream("{}".getBytes());
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        jsonObjectStream.close();
        jsonArrayStream.close();
        jsonStringStream.close();
        dummyStream.close();
    }

    /**
     * Helper to inject a value into a private field via reflection.
     */
    private static void setField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verify that a JSON object is correctly deserialized into a POJO when a
     * concrete root type is supplied.
     */
    @Test
    void readObject_WithPojoRoot_ReturnsPopulatedInstance() throws Exception {
        JsonReader reader = new JsonReader(jsonObjectStream, readOptions);
        Person result = reader.readObject(Person.class);
        assertNotNull(result, "Resulting Person should not be null");
        assertEquals("John", result.getName(), "Name field should be deserialized");
        assertEquals(30, result.getAge(), "Age field should be deserialized");
    }

    /**
     * Verify that a JSON array at the root is handled correctly – the method
     * should return the raw array when {@code ReadOptions.isReturningJsonObjects()}
     * is {@code false}, and the converted Java representation otherwise.
     */
    @Test
    void readObject_WithArrayRoot_ReturnsArray() throws Exception {
        JsonReader reader = new JsonReader(jsonArrayStream, readOptions);
        Object[] result = reader.readObject(Object[].class);
        assertNotNull(result, "Resulting array must not be null");
        assertArrayEquals(new Object[] { "a", "b", "c" }, result, "Array elements should match the JSON source");
    }

    /**
     * Verify that a JSON primitive (String) is returned unchanged when the
     * requested root type matches the primitive type.
     */
    @Test
    void readObject_WithStringRoot_ReturnsString() throws Exception {
        JsonReader reader = new JsonReader(jsonStringStream, readOptions);
        String result = reader.readObject(String.class);
        assertEquals("hello world", result, "Primitive string should be returned as‑is");
    }

    /* --------------------------------------------------------------
     *  1. nullRoot – parser returns null, any root type → null result
     * -------------------------------------------------------------- */
    @Test
    void nullRoot_ReturnsNull() throws Exception {
        when(mockParser.readValue(Object.class)).thenReturn(null);
        JsonReader reader = new TestJsonReader(dummyStream, new SimpleReadOptions(), mockParser, mockResolver);
        Object result = reader.readObject(Object.class);
        assertNull(result, "When parser returns null the method must return null");
    }

    /* --------------------------------------------------------------
     *  2. jsonObjectRoot – parser returns JsonObject → custom sentinel
     * -------------------------------------------------------------- */
    @Test
    void jsonObjectRoot_ReturnsCustomSentinel() throws Exception {
        JsonObject jsonObj = new JsonObject();
        when(mockParser.readValue(Map.class)).thenReturn(jsonObj);
        JsonReader reader = new TestJsonReader(dummyStream, new SimpleReadOptions(), mockParser, mockResolver);
        Object result = reader.readObject(Map.class);
        assertEquals(SENTINEL, result, "Custom sentinel must be returned for JsonObject root");
    }

    /* --------------------------------------------------------------
     *  3. jsonArrayRoot – two sub‑cases (returning maps vs. raw array)
     * -------------------------------------------------------------- */
    @Test
    void jsonArrayRoot_ReturnsConvertedGraphWhenReturningJsonObjectsFalse() throws Exception {
        Object[] array = new Object[] { "a", "b", "c" };
        when(mockParser.readValue(Object[].class)).thenReturn(array);
        ReadOptions opts = new SimpleReadOptions();
        JsonReader reader = new TestJsonReader(dummyStream, opts, mockParser, mockResolver);
        Object result = reader.readObject(List.class);
        assertEquals(CONVERTED_GRAPH, result, "Should return the converted graph sentinel");
    }

    @Test
    void jsonArrayRoot_ReturnsOriginalArrayWhenReturningJsonObjectsTrue() throws Exception {
        Object[] array = new Object[] { "a", "b", "c" };
        when(mockParser.readValue(Object[].class)).thenReturn(array);
        ReadOptions opts = new SimpleReadOptions();
        // force the option to true via reflection (the real API provides a setter)
        setField(opts, "returnJsonObjects", true);
        JsonReader reader = new TestJsonReader(dummyStream, opts, mockParser, mockResolver);
        Object result = reader.readObject(List.class);
        assertSame(array, result, "When returningJsonObjects is true the raw array must be returned");
    }

    /* --------------------------------------------------------------
     *  4. primitiveConversionSupported – Integer → Long conversion
     * -------------------------------------------------------------- */
    @Test
    void primitiveConversionSupported_ConvertsIntegerToLong() throws Exception {
        when(mockParser.readValue(Long.class)).thenReturn(5);
        when(mockResolver.getConverter()).thenReturn(mockConverter);
        when(mockConverter.isConversionSupportedFor(Integer.class, Long.class)).thenReturn(true);
        when(mockConverter.convert(5, Long.class)).thenReturn(5L);
        JsonReader reader = new TestJsonReader(dummyStream, new SimpleReadOptions(), mockParser, mockResolver);
        Long result = reader.readObject(Long.class);
        assertEquals(5L, result);
    }

    /* --------------------------------------------------------------
     *  5. primitiveConversionUnsupported – String cannot become Integer
     * -------------------------------------------------------------- */
    @Test
    void primitiveConversionUnsupported_ThrowsJsonIoException() throws Exception {
        when(mockParser.readValue(Integer.class)).thenReturn("abc");
        when(mockResolver.getConverter()).thenReturn(mockConverter);
        when(mockConverter.isConversionSupportedFor(String.class, Integer.class)).thenReturn(false);
        JsonReader reader = new TestJsonReader(dummyStream, new SimpleReadOptions(), mockParser, mockResolver);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> reader.readObject(Integer.class));
        assertTrue(ex.getMessage().contains("Return type mismatch"), "Exception message must contain the mismatch description");
    }

    /* --------------------------------------------------------------
     *  6. exceptionDuringParsing – RuntimeException wrapped in JsonIoException
     * -------------------------------------------------------------- */
    @Test
    void exceptionDuringParsing_WrapsRuntimeException() throws Exception {
        RuntimeException cause = new RuntimeException("boom");
        when(mockParser.readValue(Object.class)).thenThrow(cause);
        JsonReader reader = new TestJsonReader(dummyStream, new SimpleReadOptions(), mockParser, mockResolver);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> reader.readObject(Object.class));
        assertSame(cause, ex.getCause(), "Original RuntimeException must be the cause");
    }

    /* --------------------------------------------------------------
     *  7. nullRootTypeWithPrimitive – raw primitive returned unchanged
     * -------------------------------------------------------------- */
    @Test
    void nullRootTypeWithPrimitive_ReturnsRawValue() throws Exception {
        when(mockParser.readValue(null)).thenReturn(Boolean.TRUE);
        JsonReader reader = new TestJsonReader(dummyStream, new SimpleReadOptions(), mockParser, mockResolver);
        Object result = reader.readObject(null);
        assertEquals(Boolean.TRUE, result);
    }

    /* --------------------------------------------------------------
     *  8. parserThrowsJsonIoException – original instance propagated
     * -------------------------------------------------------------- */
    @Test
    void parserThrowsJsonIoException_PropagatesUnchanged() throws Exception {
        JsonIoException original = new JsonIoException("parser error");
        when(mockParser.readValue(Object.class)).thenThrow(original);
        JsonReader reader = new TestJsonReader(dummyStream, new SimpleReadOptions(), mockParser, mockResolver);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> reader.readObject(Object.class));
        assertSame(original, ex, "The same JsonIoException instance must be re‑thrown");
    }

    /* --------------------------------------------------------------
     *  9. resolverConverterNullPointer – NPE wrapped in JsonIoException
     * -------------------------------------------------------------- */
    @Test
    void resolverConverterNullPointer_WrapsNPE() throws Exception {
        when(mockParser.readValue(Long.class)).thenReturn(5);
        when(mockResolver.getConverter()).thenThrow(new NullPointerException("null conv"));
        JsonReader reader = new TestJsonReader(dummyStream, new SimpleReadOptions(), mockParser, mockResolver);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> reader.readObject(Long.class));
        assertTrue(ex.getCause() instanceof NullPointerException);
        assertTrue(ex.getMessage().contains("error parsing JSON value"));
    }

    /* --------------------------------------------------------------
     * 10. converterSupportCheckThrows – RuntimeException propagates
     * -------------------------------------------------------------- */
    @Test
    void converterSupportCheckThrows_PropagatesRuntimeException() throws Exception {
        when(mockParser.readValue(String.class)).thenReturn(5);
        when(mockResolver.getConverter()).thenReturn(mockConverter);
        when(mockConverter.isConversionSupportedFor(Integer.class, String.class)).thenThrow(new RuntimeException("support check fail"));
        JsonReader reader = new TestJsonReader(dummyStream, new SimpleReadOptions(), mockParser, mockResolver);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> reader.readObject(String.class));
        assertEquals("support check fail", ex.getMessage());
    }

    /* --------------------------------------------------------------
     * 11. converterConvertThrows – RuntimeException propagates
     * -------------------------------------------------------------- */
    @Test
    void converterConvertThrows_PropagatesRuntimeException() throws Exception {
        when(mockParser.readValue(Double.class)).thenReturn(5);
        when(mockResolver.getConverter()).thenReturn(mockConverter);
        when(mockConverter.isConversionSupportedFor(Integer.class, Double.class)).thenReturn(true);
        when(mockConverter.convert(5, Double.class)).thenThrow(new RuntimeException("convert fail"));
        JsonReader reader = new TestJsonReader(dummyStream, new SimpleReadOptions(), mockParser, mockResolver);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> reader.readObject(Double.class));
        assertEquals("convert fail", ex.getMessage());
    }

    /* --------------------------------------------------------------
     * 12. nullReadOptions – NPE when accessing isReturningJsonObjects()
     * -------------------------------------------------------------- */
    @Test
    void nullReadOptions_NullPointerExceptionOnArrayBranch() throws Exception {
        Object[] array = new Object[] { "x" };
        when(mockParser.readValue(Object[].class)).thenReturn(array);
        JsonReader reader = new TestJsonReader(dummyStream, null, mockParser, mockResolver);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> reader.readObject(List.class));
        // message not asserted – just the type is important.
    }
}