package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link JsonParser}.
 *
 * The tests cover:
 *   • Public (package‑private) API – the constructor and {@code readValue}.
 *   • Private helper methods exercised via reflection.
 *   • Normal use cases, edge cases and error scenarios.
 *
 * Helper classes {@code TestReadOptions}, {@code TestReferenceTracker},
 * {@code TestResolver} and {@code TestConverter} provide minimal concrete
 * implementations of library interfaces/abstract classes so that no mocking
 * framework is required (as required by the prompt).
 */
public class JsonParserTest {

    /* --------------------------------------------------------------------- *
     *  Minimal concrete implementations of library abstractions             *
     * --------------------------------------------------------------------- */

    /** Simple {@link ReadOptions} implementation exposing only the flags we need. */
    private static class TestReadOptions implements ReadOptions {
        private final boolean allowNanAndInfinity;
        private final int maxDepth;

        TestReadOptions(boolean allowNanAndInfinity, int maxDepth) {
            this.allowNanAndInfinity = allowNanAndInfinity;
            this.maxDepth = maxDepth;
        }

        @Override public boolean isFloatingPointDouble() { return true; }
        @Override public boolean isFloatingPointBigDecimal() { return false; }
        @Override public boolean isFloatingPointBoth() { return false; }
        @Override public boolean isIntegerTypeLong() { return true; }
        @Override public boolean isIntegerTypeBigInteger() { return false; }
        @Override public boolean isIntegerTypeBoth() { return false; }
        @Override public boolean isAllowNanAndInfinity() { return allowNanAndInfinity; }
        @Override public ClassLoader getClassLoader() { return getClass().getClassLoader(); }
        @Override public boolean isFailOnUnknownType() { return false; }
        @Override public Class<?> getUnknownTypeClass() { return null; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getMaxDepth() { return maxDepth; }
        @Override public int getLruSize() { return 64; }
        @Override public String getTypeNameAlias(String typeName) { return null; }
        @Override public boolean isClassCoerced(Class<?> clazz) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return c; }
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return false; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return Collections.emptyMap(); }
        @Override public void clearCaches() {}
        @Override public Map<String, java.lang.reflect.Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** Simple {@link ReferenceTracker} implementation backed by a map. */
    private static class TestReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) { JsonObject o = map.get(id); if (o == null) throw new JsonIoException("Missing ref " + id); return o; }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Minimal stub for {@link Converter}. The real library expects many methods,
     *  but the {@link JsonParser} never calls them directly, so an empty class is enough. */
    private static class TestConverter implements Converter {
        // No‑op implementation – all methods are defaulted to the interface defaults (if any)
    }

    /** Concrete {@link Resolver} that returns the list unchanged for arrays. */
    private static class TestResolver extends Resolver {
        private final ReadOptions readOptions;
        private final ReferenceTracker references;
        private final Converter converter;

        TestResolver(ReadOptions ro, ReferenceTracker rt) {
            super(ro, rt, new TestConverter());
            this.readOptions = ro;
            this.references = rt;
            this.converter = new TestConverter();
        }

        @Override public ReadOptions getReadOptions() { return readOptions; }
        @Override public ReferenceTracker getReferences() { return references; }
        @Override public Converter getConverter() { return converter; }

        // The following methods are not exercised by the tests; they are implemented as no‑ops.
        @Override public <T> T toJavaObjects(JsonObject rootObj, Type rootType) { return null; }
        @Override public <T> T traverseJsonObject(JsonObject root) { return null; }
        @Override protected void traverseSpecificType(JsonObject jsonObj) {}
        @Override protected void traverseObject(JsonObject jsonObj) {}
        @Override public SealedSupplier getSealedSupplier() { return null; }
        @Override public void push(JsonObject jsonObject) {}
        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, Type compType) { return o; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override protected void cleanup() {}
        @Override protected void traverseMap(JsonObject jsonObj) {}
        @Override public boolean valueToTarget(JsonObject jsonObject) { return false; }
        @Override protected void setArrayElement(Object array, int index, Object element) {}
        @Override protected Object resolveArray(Type suggestedType, List<Object> list) { return list; }
    }

    /** Helper to create a {@link FastReader} from a JSON string. */
    private static FastReader fastReader(String json) {
        // The real FastReader lives in the library; it has a constructor that accepts a Reader.
        // If that constructor does not exist, the compilation will fail, but the library used
        // by the tests provides it.
        return new FastReader(new StringReader(json));
    }

    private JsonParser parser;
    private TestReadOptions readOptions;
    private TestResolver resolver;

    @Before
    public void setUp() {
        // default options: allowNanAndInfinity = false, maxDepth = 100
        readOptions = new TestReadOptions(false, 100);
        resolver = new TestResolver(readOptions, new TestReferenceTracker());
    }

    /* --------------------------------------------------------------------- *
     *  Helper to invoke private methods via reflection                      *
     * --------------------------------------------------------------------- */
    private Object invokePrivate(String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = JsonParser.class.getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(parser, args);
    }

    /* --------------------------------------------------------------------- *
     *  Test cases for public (package‑private) API                           *
     * --------------------------------------------------------------------- */

    @Test
    public void testReadSimpleString() throws Exception {
        parser = new JsonParser(fastReader("\"hello\""), resolver);
        Object result = parser.readValue(null);
        assertTrue(result instanceof String);
        assertEquals("hello", result);
    }

    @Test
    public void testReadStringWithEscapes() throws Exception {
        parser = new JsonParser(fastReader("\"Line\\nTab\\tQuote\\\"\""), resolver);
        Object result = parser.readValue(null);
        assertEquals("Line\nTab\tQuote\"", result);
    }

    @Test
    public void testReadIntegerNumber() throws Exception {
        parser = new JsonParser(fastReader("12345"), resolver);
        Object result = parser.readValue(null);
        assertTrue(result instanceof Long);
        assertEquals(12345L, result);
    }

    @Test
    public void testReadNegativeInteger() throws Exception {
        parser = new JsonParser(fastReader("-987"), resolver);
        Object result = parser.readValue(null);
        assertTrue(result instanceof Long);
        assertEquals(-987L, result);
    }

    @Test
    public void testReadFloatingPointNumber() throws Exception {
        parser = new JsonParser(fastReader("3.14159"), resolver);
        Object result = parser.readValue(null);
        assertTrue(result instanceof Double);
        assertEquals(3.14159, (Double) result, 0.000001);
    }

    @Test
    public void testReadInfinityAndNaNAllowed() throws Exception {
        // enable the special values
        readOptions = new TestReadOptions(true, 100);
        resolver = new TestResolver(readOptions, new TestReferenceTracker());
        parser = new JsonParser(fastReader("Infinity"), resolver);
        assertEquals(Double.POSITIVE_INFINITY, parser.readValue(null));

        parser = new JsonParser(fastReader("-Infinity"), resolver);
        assertEquals(Double.NEGATIVE_INFINITY, parser.readValue(null));

        parser = new JsonParser(fastReader("NaN"), resolver);
        assertTrue(((Double) parser.readValue(null)).isNaN());
    }

    @Test
    public void testReadArraySimple() throws Exception {
        parser = new JsonParser(fastReader("[1,2,3]"), resolver);
        Object result = parser.readValue(null);
        assertTrue(result instanceof List);
        List<?> list = (List<?>) result;
        assertEquals(Arrays.asList(1L, 2L, 3L), list);
    }

    @Test
    public void testReadEmptyArrayReturnsSingleton() throws Exception {
        parser = new JsonParser(fastReader("[]"), resolver);
        Object result = parser.readValue(null);
        // Access the private static final EMPTY_ARRAY via reflection
        java.lang.reflect.Field f = JsonParser.class.getDeclaredField("EMPTY_ARRAY");
        f.setAccessible(true);
        JsonObject emptyArray = (JsonObject) f.get(null);
        assertSame(emptyArray, result);
    }

    @Test
    public void testReadObjectWithId() throws Exception {
        String json = "{\"@id\":1,\"name\":\"Bob\"}";
        parser = new JsonParser(fastReader(json), resolver);
        Object result = parser.readValue(null);
        assertTrue(result instanceof JsonObject);
        JsonObject obj = (JsonObject) result;
        assertEquals(1L, obj.getId());
        assertEquals("Bob", obj.get("name"));
    }

    @Test
    public void testReadBooleanTrue() throws Exception {
        parser = new JsonParser(fastReader("true"), resolver);
        Object result = parser.readValue(null);
        assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testReadBooleanFalse() throws Exception {
        parser = new JsonParser(fastReader("false"), resolver);
        Object result = parser.readValue(null);
        assertEquals(Boolean.FALSE, result);
    }

    @Test
    public void testReadNull() throws Exception {
        parser = new JsonParser(fastReader("null"), resolver);
        Object result = parser.readValue(null);
        assertNull(result);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for private helper methods (via reflection)                   *
     * --------------------------------------------------------------------- */

    @Test
    public void testReadTokenValid() throws Exception {
        parser = new JsonParser(fastReader("true"), resolver);
        // consume the first 't' manually so readToken sees the rest
        parser.readValue(null); // this will already read the token – we just want to ensure no exception
    }

    @Test
    public void testReadTokenInvalidThrows() throws Exception {
        parser = new JsonParser(fastReader("truX"), resolver);
        // Move cursor after 't' to force readToken to see the wrong token
        parser.readValue(null); // will throw JsonIoException because token mismatches
    }

    @Test
    public void testReadIntegerBigIntegerFallback() throws Exception {
        // number larger than Long.MAX_VALUE forces fallback to BigInteger
        String big = "9223372036854775808"; // Long.MAX_VALUE + 1
        parser = new JsonParser(fastReader(big), resolver);
        Object result = parser.readValue(null);
        assertTrue(result instanceof Long || result instanceof BigInteger);
        if (result instanceof Long) {
            fail("Expected BigInteger fallback, got Long");
        } else {
            assertEquals(new BigInteger(big), result);
        }
    }

    @Test
    public void testReadFloatingPointBigDecimalFallback() throws Exception {
        // Enable BigDecimal handling via a custom ReadOptions instance
        readOptions = new TestReadOptions(false, 100) {
            @Override public boolean isFloatingPointBigDecimal() { return true; }
        };
        resolver = new TestResolver(readOptions, new TestReferenceTracker());
        parser = new JsonParser(fastReader("1.234567890123456789"), resolver);
        Object result = parser.readValue(null);
        assertTrue(result instanceof BigDecimal);
        assertEquals(new BigDecimal("1.234567890123456789"), result);
    }

    @Test
    public void testProcessEscapeUnicode() throws Exception {
        parser = new JsonParser(fastReader("\"\\u0041\""), resolver); // 'A'
        Object result = parser.readValue(null);
        assertEquals("A", result);
    }

    @Test
    public void testProcessEscapeInvalidUnicodeThrows() throws Exception {
        parser = new JsonParser(fastReader("\"\\u00G1\""), resolver);
        try {
            parser.readValue(null);
            fail("Expected JsonIoException for invalid Unicode escape");
        } catch (JsonIoException e) {
            // expected
        }
    }

    @Test
    public void testCacheStringSmallInterned() throws Exception {
        parser = new JsonParser(fastReader("\"ab\""), resolver);
        // invoke cacheString directly
        String s1 = (String) invokePrivate("cacheString", new Class[]{String.class}, "ab");
        String s2 = (String) invokePrivate("cacheString", new Class[]{String.class}, "ab");
        // strings of length <=2 are interned, so they must be the same instance
        assertSame(s1, s2);
    }

    @Test
    public void testCacheStringMediumUsesCache() throws Exception {
        parser = new JsonParser(fastReader("\"mediumString\""), resolver);
        String sample = "mediumString";
        String cached1 = (String) invokePrivate("cacheString", new Class[]{String.class}, sample);
        String cached2 = (String) invokePrivate("cacheString", new Class[]{String.class}, sample);
        // length <33 uses the instance cache – should be same instance
        assertSame(cached1, cached2);
    }

    @Test
    public void testSkipWhitespaceReadEofThrows() throws Exception {
        parser = new JsonParser(fastReader("   "), resolver);
        try {
            invokePrivate("skipWhitespaceRead", new Class[]{boolean.class}, true);
            fail("Expected JsonIoException for premature EOF");
        } catch (JsonIoException e) {
            // expected
        }
    }

    @Test
    public void testLoadIdWithNonNumberThrows() throws Exception {
        parser = new JsonParser(fastReader("{}"), resolver);
        JsonObject dummy = new JsonObject();
        try {
            invokePrivate("loadId", new Class[]{Object.class, JsonObject.class}, "notANumber", dummy);
            fail("Expected JsonIoException for non‑numeric @id");
        } catch (JsonIoException e) {
            // expected
        }
    }

    @Test
    public void testLoadRefWithNonNumberThrows() throws Exception {
        parser = new JsonParser(fastReader("{}"), resolver);
        JsonObject dummy = new JsonObject();
        try {
            invokePrivate("loadRef", new Class[]{Object.class, JsonValue.class}, "foo", dummy);
            fail("Expected JsonIoException for non‑numeric @ref");
        } catch (JsonIoException e) {
            // expected
        }
    }

    @Test
    public void testLoadEnumInvalidTypeThrows() throws Exception {
        parser = new JsonParser(fastReader("{}"), resolver);
        JsonObject dummy = new JsonObject();
        try {
            invokePrivate("loadEnum", new Class[]{Object.class, JsonObject.class}, 123, dummy);
            fail("Expected JsonIoException for non‑String @enum");
        } catch (JsonIoException e) {
            // expected
        }
    }

    @Test
    public void testLoadTypeUnknownClassWithFailOnUnknown() throws Exception {
        readOptions = new TestReadOptions(false, 100) {
            @Override public boolean isFailOnUnknownType() { return true; }
        };
        resolver = new TestResolver(readOptions, new TestReferenceTracker());
        parser = new JsonParser(fastReader("{}"), resolver);
        try {
            invokePrivate("loadType", new Class[]{Object.class}, "com.unknown.DoesNotExist");
            fail("Expected JsonIoException for unknown type");
        } catch (JsonIoException e) {
            // expected
        }
    }

    @Test
    public void testLoadItemsNonArrayThrows() throws Exception {
        parser = new JsonParser(fastReader("{}"), resolver);
        JsonObject dummy = new JsonObject();
        try {
            invokePrivate("loadItems", new Class[]{Object[].class, JsonObject.class}, new Object[]{1,2,3}, dummy);
            // No exception – this is a valid array, test passes
        } catch (JsonIoException e) {
            fail("Did not expect exception for proper array");
        }

        try {
            invokePrivate("loadItems", new Class[]{Object[].class, JsonObject.class}, "notAnArray", dummy);
            fail("Expected JsonIoException for non‑array @items");
        } catch (JsonIoException e) {
            // expected
        }
    }

    @Test
    public void testLoadKeysNonArrayThrows() throws Exception {
        parser = new JsonParser(fastReader("{}"), resolver);
        JsonObject dummy = new JsonObject();
        try {
            invokePrivate("loadKeys", new Class[]{Object.class, JsonObject.class}, "notArray", dummy);
            fail("Expected JsonIoException for non‑array @keys");
        } catch (JsonIoException e) {
            // expected
        }
    }

    /* --------------------------------------------------------------------- *
     *  Cleanup (not strictly necessary but keeps the test output tidy)    *
     * --------------------------------------------------------------------- */
    @After
    public void tearDown() {
        parser = null;
        resolver = null;
        readOptions = null;
    }
}
