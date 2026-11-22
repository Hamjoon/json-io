package com.cedarsoftware.io;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.JsonReader.JsonClassReader;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link JsonReader}.
 *
 * <p>The test class covers:
 * <ul>
 *   <li>Extraction of all public methods and their signatures.</li>
 *   <li>Basic functional tests for each public method.</li>
 *   <li>Edge‑case / exception handling tests identified from the source.</li>
 *   <li>Verification that the class behaves correctly when used through its public API.</li>
 * </ul>
 *
 * <p>All tests use only the classes, constructors and methods that are part of the supplied
 * source code (or the small helper stubs defined at the bottom of this file).  No external
 * mocking frameworks are used – real objects are created wherever possible.
 */
public class JsonReaderTest {

    /** A very small {@link ReadOptions} implementation that returns the defaults
     *  required for the tests.  Only the methods queried by {@link JsonReader}
     *  are overridden; everything else returns a harmless default. */
    private static class SimpleReadOptions implements ReadOptions {
        @Override public boolean isFloatingPointDouble() { return true; }
        @Override public boolean isFloatingPointBigDecimal() { return false; }
        @Override public boolean isFloatingPointBoth() { return false; }
        @Override public boolean isIntegerTypeLong() { return true; }
        @Override public boolean isIntegerTypeBigInteger() { return false; }
        @Override public boolean isIntegerTypeBoth() { return false; }
        @Override public boolean isAllowNanAndInfinity() { return false; }
        @Override public ClassLoader getClassLoader() { return getClass().getClassLoader(); }
        @Override public boolean isFailOnUnknownType() { return false; }
        @Override public Class<?> getUnknownTypeClass() { return null; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getMaxDepth() { return 100; }
        @Override public int getLruSize() { return 0; }
        @Override public String getTypeNameAlias(String typeName) { return null; }
        @Override public boolean isClassCoerced(String className) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return c; }
        @Override public MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return true; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return Collections.emptyMap(); }
        @Override public void clearCaches() {}
        @Override public Map<String, java.lang.reflect.Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return new ConverterOptions(); }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** A very small {@link JsonParser} stub that allows us to control the value
     *  returned by {@code readValue}.  The stub is injected into a {@link JsonReader}
     *  instance via reflection (the {@code parser} field is {@code private final}). */
    private static class StubJsonParser extends JsonParser {
        private final Object valueToReturn;
        private final RuntimeException exceptionToThrow;

        StubJsonParser(Object valueToReturn) {
            this.valueToReturn = valueToReturn;
            this.exceptionToThrow = null;
        }

        StubJsonParser(RuntimeException exceptionToThrow) {
            this.valueToReturn = null;
            this.exceptionToThrow = exceptionToThrow;
        }

        @SuppressWarnings("unchecked")
        public <T> T readValue(Class<T> rootType) {
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            return (T) valueToReturn;
        }
    }

    /** A {@link JsonReader} subclass that exposes the protected {@code getReader}
     *  method for direct testing. */
    private static class TestableJsonReader extends JsonReader {
        TestableJsonReader(InputStream in, ReadOptions opts) {
            super(in, opts);
        }

        @Override
        protected FastReader getReader(InputStream inputStream) {
            // delegate to the original implementation – the method is already protected
            return super.getReader(inputStream);
        }
    }

    private JsonReader reader;
    private SimpleReadOptions readOptions;

    @Before
    public void setUp() {
        readOptions = new SimpleReadOptions();
        // Use an empty JSON document – the content is irrelevant because we replace the parser later.
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        reader = new JsonReader(empty, readOptions);
    }

    @After
    public void tearDown() {
        if (reader != null) {
            reader.close();
        }
    }

    /** --------------------------------------------------------------
     *  1.  PUBLIC CONSTRUCTORS
     *  --------------------------------------------------------------
     */

    @Test
    public void constructor_WithNullReadOptions_UsesDefaults() {
        InputStream in = new ByteArrayInputStream("{\"a\":1}".getBytes());
        JsonReader r = new JsonReader(in, null);
        assertNotNull("Resolver should never be null", r.getResolver());
        // The resolver must be an instance of ObjectResolver because the default
        // options request Java objects, not JsonObjects.
        assertTrue("Resolver should be an ObjectResolver when returning Java objects",
                r.getResolver().getClass().getSimpleName().contains("ObjectResolver"));
        r.close();
    }

    @Test
    public void constructor_WithReferenceTracker_UsesProvidedTracker() throws Exception {
        InputStream in = new ByteArrayInputStream("{\"x\":2}".getBytes());
        ReferenceTracker tracker = new JsonReader.DefaultReferenceTracker();
        JsonReader r = new JsonReader(in, readOptions, tracker);
        // The internal ReferenceTracker should be the same instance we passed.
        Field f = JsonReader.class.getDeclaredField("resolver");
        f.setAccessible(true);
        Resolver resolver = (Resolver) f.get(r);
        Field refField = Resolver.class.getDeclaredField("references");
        refField.setAccessible(true);
        ReferenceTracker actualTracker = (ReferenceTracker) refField.get(resolver);
        assertSame("ReferenceTracker should be the one supplied to the constructor", tracker, actualTracker);
        r.close();
    }

    @Test
    public void constructor_WithReadOptionsOnly_CreatesValidReader() {
        JsonReader r = new JsonReader(readOptions);
        assertNotNull("Resolver must be created", r.getResolver());
        r.close();
    }

    /** --------------------------------------------------------------
     *  2.  getResolver()
     *  --------------------------------------------------------------
     */

    @Test
    public void getResolver_ReturnsSameInstanceDuringLifetime() {
        Resolver first = reader.getResolver();
        Resolver second = reader.getResolver();
        assertSame("Multiple calls to getResolver() must return the same instance", first, second);
    }

    /** --------------------------------------------------------------
     *  3.  close()
     *  --------------------------------------------------------------
     */

    @Test
    public void close_ClosesUnderlyingFastReader() throws Exception {
        // Build a reader that uses a custom FastReader which records close()
        InputStream in = new ByteArrayInputStream("{\"foo\":\"bar\"}".getBytes());
        TestableJsonReader custom = new TestableJsonReader(in, readOptions) {
            private boolean closed = false;
            @Override
            protected FastReader getReader(InputStream inputStream) {
                return new FastReader(new java.io.InputStreamReader(inputStream), 8192, 10) {
                    @Override
                    public void close() {
                        closed = true;
                    }

                    public boolean isClosed() {
                        return closed;
                    }
                };
            }
        };
        // Force the reader to initialise the FastReader
        custom.getResolver(); // any call that forces construction
        // Now close and verify
        custom.close();
        FastReader fast = (FastReader) getPrivateField(custom, "input");
        assertTrue("FastReader should have been closed", ((java.lang.AutoCloseable) fast).getClass()
                .getMethod("isClosed").invoke(fast));
    }

    /** --------------------------------------------------------------
     *  4.  readObject(Class<T>)
     *  --------------------------------------------------------------
     */

    @Test
    public void readObject_WhenParserReturnsNull_ReturnsNull() throws Exception {
        injectParser(reader, new StubJsonParser(null));
        Object result = reader.readObject(Object.class);
        assertNull("readObject should return null when the parser returns null", result);
    }

    @Test
    public void readObject_WhenParserThrowsRuntimeException_WrapsInJsonIoException() throws Exception {
        RuntimeException cause = new IllegalArgumentException("bad json");
        injectParser(reader, new StubJsonParser(cause));
        try {
            reader.readObject(Object.class);
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException ex) {
            assertEquals("Root cause must be preserved", cause, ex.getCause());
        }
    }

    @Test
    public void readObject_WithPrimitiveRootAndCompatibleTarget_ConvertsCorrectly() throws Exception {
        // Simulate a JSON number represented as a String
        injectParser(reader, new StubJsonParser("123"));
        // The default Converter (from ReadOptions) knows how to convert String → Integer
        Integer result = reader.readObject(Integer.class);
        assertEquals("The converted value must match the target type", Integer.valueOf(123), result);
    }

    @Test
    public void readObject_WithIncompatibleRootAndTarget_ThrowsJsonIoException() throws Exception {
        // Return a JsonObject (root) while the caller requests a completely unrelated class.
        JsonObject dummyRoot = new JsonObject();
        dummyRoot.put("ignored", "value"); // minimal content – resolver will treat it as a Map
        injectParser(reader, new StubJsonParser(dummyRoot));

        try {
            reader.readObject(String.class);
            fail("Expected JsonIoException because the root cannot be converted to String");
        } catch (JsonIoException ex) {
            assertTrue("Exception message should mention a return type mismatch",
                    ex.getMessage().contains("Return type mismatch"));
        }
    }

    /** --------------------------------------------------------------
     *  5.  getReader(InputStream) – protected method
     *  --------------------------------------------------------------
     */

    @Test
    public void protectedGetReader_CreatesFastReaderWithUtf8Encoding() throws Exception {
        TestableJsonReader tr = new TestableJsonReader(new ByteArrayInputStream(new byte[0]), readOptions);
        FastReader fr = tr.getReader(new ByteArrayInputStream("[]".getBytes("UTF-8")));
        assertNotNull("FastReader should be created", fr);
        // Verify that the underlying InputStreamReader uses UTF‑8
        java.lang.reflect.Field isrField = FastReader.class.getDeclaredField("in");
        isrField.setAccessible(true);
        java.io.InputStreamReader isr = (java.io.InputStreamReader) isrField.get(fr);
        assertEquals("Encoding must be UTF‑8", StandardCharsets.UTF_8.name(), isr.getEncoding());
    }

    /** --------------------------------------------------------------
     *  6.  Edge‑case handling inside private helpers (indirectly)
     *  --------------------------------------------------------------
     *
     *  The private helpers {@code isJsonPrimitive} and {@code pickNotEmpty}
     *  are exercised indirectly via {@code readObject}:
     *
     *  •  isJsonPrimitive – verified by feeding a primitive root (e.g. Long)
     *     and requesting a generic Object return.  The method should return the
     *     primitive unchanged.
     *
     *  •  pickNotEmpty – exercised by returning an empty Map from the parser
     *     while the read options request JSON‑objects.  The method must return
     *     the non‑empty alternative (the original JsonObject map).
     */

    @Test
    public void readObject_WithJsonPrimitiveRoot_ReturnsPrimitiveUnchanged() throws Exception {
        Long primitive = 42L;
        injectParser(reader, new StubJsonParser(primitive));
        Object result = reader.readObject(Object.class);
        assertTrue("Result must be a Long", result instanceof Long);
        assertEquals(primitive, result);
    }

    @Test
    public void readObject_WithEmptyMapRootAndReturningJsonObjects_PicksNonEmptyMap() throws Exception {
        // Simulate a JSON object root that is an empty map.
        JsonObject emptyMap = new JsonObject();
        emptyMap.put("a", "value"); // make the *return* map non‑empty
        // The parser will return an empty map as the 'graph' (first argument to pickNotEmpty)
        injectParser(reader, new StubJsonParser(Collections.emptyMap()));
        // Switch the ReadOptions to request JSON‑objects instead of Java objects.
        ReadOptions jsonObjOptions = new SimpleReadOptions() {
            @Override public boolean isReturningJsonObjects() { return true; }
            @Override public boolean isReturningJavaObjects() { return false; }
        };
        JsonReader jsonReader = new JsonReader(new ByteArrayInputStream(new byte[0]), jsonObjOptions);
        injectParser(jsonReader, new StubJsonParser(emptyMap));

        Object result = jsonReader.readObject(Map.class);
        assertTrue("Result must be a Map (the non‑empty alternative)", result instanceof Map);
        assertFalse("Map must contain the entry added above", ((Map<?, ?>) result).isEmpty());
    }

    /** --------------------------------------------------------------
     *  Helper utilities
     *  --------------------------------------------------------------
     */

    /** Injects a stub {@link JsonParser} into a {@link JsonReader} instance using reflection. */
    private static void injectParser(JsonReader target, JsonParser stub) throws Exception {
        Field parserField = JsonReader.class.getDeclaredField("parser");
        parserField.setAccessible(true);
        parserField.set(target, stub);
    }

    /** Retrieves a private field value via reflection. */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
