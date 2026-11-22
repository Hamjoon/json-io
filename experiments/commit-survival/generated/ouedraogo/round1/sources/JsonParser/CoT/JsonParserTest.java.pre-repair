package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import org.junit.Test;

import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

import static org.junit.Assert.*;

public class JsonParserTest {

    /* ----------------------------------------------------------------------
     * Helper test doubles (minimal implementations) required to instantiate
     * JsonParser.  They deliberately implement only the members that JsonParser
     * touches during the tests.
     * ---------------------------------------------------------------------- */

    /** Simple ReadOptions implementation – all flags are false / defaults. */
    private static class TestReadOptions implements ReadOptions {
        private final boolean allowNanAndInfinity;
        private final int maxDepth;
        private final boolean failOnUnknownType;
        private final Class<?> unknownTypeClass;
        private final Map<String, String> typeAliases = new HashMap<>();

        TestReadOptions() {
            this(false, 100, false, null);
        }

        TestReadOptions(boolean allowNanAndInfinity, int maxDepth,
                        boolean failOnUnknownType, Class<?> unknownTypeClass) {
            this.allowNanAndInfinity = allowNanAndInfinity;
            this.maxDepth = maxDepth;
            this.failOnUnknownType = failOnUnknownType;
            this.unknownTypeClass = unknownTypeClass;
        }

        @Override public boolean isFloatingPointDouble() { return true; }
        @Override public boolean isFloatingPointBigDecimal() { return false; }
        @Override public boolean isFloatingPointBoth() { return false; }
        @Override public boolean isIntegerTypeLong() { return true; }
        @Override public boolean isIntegerTypeBigInteger() { return false; }
        @Override public boolean isIntegerTypeBoth() { return false; }
        @Override public boolean isAllowNanAndInfinity() { return allowNanAndInfinity; }
        @Override public ClassLoader getClassLoader() { return Thread.currentThread().getContextClassLoader(); }
        @Override public boolean isFailOnUnknownType() { return failOnUnknownType; }
        @Override public Class<?> getUnknownTypeClass() { return unknownTypeClass; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getMaxDepth() { return maxDepth; }
        @Override public int getLruSize() { return 2500; }
        @Override public String getTypeNameAlias(String typeName) { return typeAliases.get(typeName); }
        @Override public boolean isClassCoerced(String className) { return false; }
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

        // Helper to add an alias for @type handling tests
        void addAlias(String original, String alias) {
            typeAliases.put(original, alias);
        }
    }

    /** Simple ReferenceTracker that records ids → JsonObject mappings. */
    private static class TestReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(JsonObject jObj) { return null; }
        @Override public JsonObject get(Long jObj) { return map.get(jObj); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Minimal concrete Resolver – all traversal methods are no‑ops. */
    private static class TestResolver extends Resolver {
        TestResolver(ReadOptions ro, ReferenceTracker rt) {
            super(ro, rt, null);
        }

        @Override public ReadOptions getReadOptions() { return super.getReadOptions(); }
        @Override public ReferenceTracker getReferences() { return super.getReferences(); }
        @Override public Converter getConverter() { return null; }
        @Override public <T> T toJavaObjects(JsonObject rootObj, Class<T> root) { return null; }
        @Override public <T> T traverseJsonObject(JsonObject root) { return null; }
        @Override public void traverseSpecificType(JsonObject jsonObj) {}
        @Override public SealedSupplier getSealedSupplier() { return null; }
        @Override public void push(JsonObject jsonObject) {}
        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {}
        @Override protected void cleanup() {}
        @Override protected void traverseMap(JsonObject jsonObj) {}
        @Override public boolean valueToTarget(JsonObject jsonObject) { return false; }
        @Override public boolean isConvertable(Class<?> type) { return false; }
    }

    /** Utility to create a JsonParser for a given JSON string and options. */
    private JsonParser parserFor(String json, TestReadOptions opts) throws Exception {
        Reader r = new StringReader(json);
        FastReader fr = new FastReader(r);
        TestReferenceTracker tracker = new TestReferenceTracker();
        TestResolver resolver = new TestResolver(opts, tracker);
        return new JsonParser(fr, resolver);
    }

    /* ----------------------------------------------------------------------
     * 1. readString – normal, escape sequences, unicode, invalid escape
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadStringSimple() throws Exception {
        JsonParser p = parserFor("\"hello world\"", new TestReadOptions());
        Object v = p.readValue(null);
        assertEquals("hello world", v);
    }

    @Test
    public void testReadStringEscapes() throws Exception {
        JsonParser p = parserFor("\"line\\nbreak\\tTab\"", new TestReadOptions());
        Object v = p.readValue(null);
        assertEquals("line\nbreak\tTab", v);
    }

    @Test
    public void testReadStringUnicode() throws Exception {
        JsonParser p = parserFor("\"Unicode:\\u0041\"", new TestReadOptions());
        Object v = p.readValue(null);
        assertEquals("Unicode:A", v);
    }

    @Test(expected = JsonIoException.class)
    public void testReadStringInvalidEscape() throws Exception {
        JsonParser p = parserFor("\"bad\\xescape\"", new TestReadOptions());
        p.readValue(null); // should throw
    }

    /* ----------------------------------------------------------------------
     * 2. readNumber – integers, negatives, floating point, NaN/Infinity handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadNumberInteger() throws Exception {
        JsonParser p = parserFor("12345", new TestReadOptions());
        Object v = p.readValue(null);
        assertTrue(v instanceof Long);
        assertEquals(12345L, v);
    }

    @Test
    public void testReadNumberNegativeInteger() throws Exception {
        JsonParser p = parserFor("-6789", new TestReadOptions());
        Object v = p.readValue(null);
        assertTrue(v instanceof Long);
        assertEquals(-6789L, v);
    }

    @Test
    public void testReadNumberFloatingPoint() throws Exception {
        JsonParser p = parserFor("3.14159", new TestReadOptions());
        Object v = p.readValue(null);
        assertTrue(v instanceof Double);
        assertEquals(3.14159, (Double) v, 0.000001);
    }

    @Test
    public void testReadNumberInfinityAllowed() throws Exception {
        TestReadOptions opts = new TestReadOptions(true, 100, false, null);
        JsonParser p = parserFor("Infinity", opts);
        Object v = p.readValue(null);
        assertTrue(v instanceof Double);
        assertEquals(Double.POSITIVE_INFINITY, (Double) v, 0.0);
    }

    @Test
    public void testReadNumberNegativeInfinityAllowed() throws Exception {
        TestReadOptions opts = new TestReadOptions(true, 100, false, null);
        JsonParser p = parserFor("-Infinity", opts);
        Object v = p.readValue(null);
        assertTrue(v instanceof Double);
        assertEquals(Double.NEGATIVE_INFINITY, (Double) v, 0.0);
    }

    @Test
    public void testReadNumberNaNAllowed() throws Exception {
        TestReadOptions opts = new TestReadOptions(true, 100, false, null);
        JsonParser p = parserFor("NaN", opts);
        Object v = p.readValue(null);
        assertTrue(v instanceof Double);
        assertTrue(Double.isNaN((Double) v));
    }

    @Test(expected = JsonIoException.class)
    public void testReadNumberInfinityNotAllowed() throws Exception {
        // allowNanAndInfinity = false -> parser treats 'I' as start of a normal number and fails
        JsonParser p = parserFor("Infinity", new TestReadOptions(false, 100, false, null));
        p.readValue(null);
    }

    /* ----------------------------------------------------------------------
     * 3. readValue – booleans, null, empty array token, simple array
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadValueBooleanTrue() throws Exception {
        JsonParser p = parserFor("true", new TestReadOptions());
        Object v = p.readValue(null);
        assertEquals(Boolean.TRUE, v);
    }

    @Test
    public void testReadValueBooleanFalse() throws Exception {
        JsonParser p = parserFor("false", new TestReadOptions());
        Object v = p.readValue(null);
        assertEquals(Boolean.FALSE, v);
    }

    @Test
    public void testReadValueNull() throws Exception {
        JsonParser p = parserFor("null", new TestReadOptions());
        Object v = p.readValue(null);
        assertNull(v);
    }

    @Test
    public void testReadEmptyArrayToken() throws Exception {
        JsonParser p = parserFor("]", new TestReadOptions());
        Object v = p.readValue(null);
        assertTrue(v instanceof JsonObject);
        JsonObject jo = (JsonObject) v;
        assertEquals(0, jo.size());
    }

    @Test
    public void testReadSimpleArray() throws Exception {
        JsonParser p = parserFor("[1,2,3]", new TestReadOptions());
        Object v = p.readValue(null);
        assertTrue(v instanceof Object[]);
        Object[] arr = (Object[]) v;
        assertArrayEquals(new Long[]{1L, 2L, 3L}, arr);
    }

    /* ----------------------------------------------------------------------
     * 4. readJsonObject – empty object, object with @id, @ref, @type handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadEmptyObject() throws Exception {
        JsonParser p = parserFor("{}", new TestReadOptions());
        Object v = p.readValue(null);
        assertTrue(v instanceof JsonObject);
        JsonObject jo = (JsonObject) v;
        assertEquals(0, jo.size());
    }

    @Test
    public void testReadObjectWithId() throws Exception {
        TestReadOptions opts = new TestReadOptions();
        JsonParser p = parserFor("{\"@id\":42,\"name\":\"Bob\"}", opts);
        JsonObject jo = (JsonObject) p.readValue(null);
        assertEquals(42L, jo.getId());
        assertEquals("Bob", jo.get("name"));
        // Verify that the ReferenceTracker stored the mapping
        ReferenceTracker rt = ((TestResolver) p.references.getClass()
                .cast(p.references)).getReferences(); // retrieve via parser's private field via reflection
        // Use reflection to get the private field 'references'
        java.lang.reflect.Field f = JsonParser.class.getDeclaredField("references");
        f.setAccessible(true);
        ReferenceTracker internalRt = (ReferenceTracker) f.get(p);
        assertEquals(jo, internalRt.get(42L));
    }

    @Test(expected = JsonIoException.class)
    public void testLoadIdInvalidType() throws Exception {
        JsonParser p = parserFor("{\"@id\":\"notANumber\"}", new TestReadOptions());
        p.readValue(null); // should fail when processing @id
    }

    @Test(expected = JsonIoException.class)
    public void testLoadRefInvalidType() throws Exception {
        JsonParser p = parserFor("{\"@ref\":\"bad\"}", new TestReadOptions());
        p.readValue(null);
    }

    @Test
    public void testLoadTypeKnownClass() throws Exception {
        // Use java.lang.String as a known type
        JsonParser p = parserFor("{\"@type\":\"java.lang.String\",\"value\":\"test\"}", new TestReadOptions());
        JsonObject jo = (JsonObject) p.readValue(null);
        assertEquals(String.class, jo.getJavaType());
    }

    @Test(expected = JsonIoException.class)
    public void testLoadTypeUnknownClassFail() throws Exception {
        TestReadOptions opts = new TestReadOptions();
        // configure failOnUnknownType = true
        java.lang.reflect.Field f = TestReadOptions.class.getDeclaredField("failOnUnknownType");
        f.setAccessible(true);
        f.set(opts, true);
        JsonParser p = parserFor("{\"@type\":\"com.not.Existing\"}", opts);
        p.readValue(null);
    }

    @Test
    public void testLoadTypeUnknownClassFallback() throws Exception {
        TestReadOptions opts = new TestReadOptions(false, 100, false, null);
        JsonParser p = parserFor("{\"@type\":\"com.not.Existing\"}", opts);
        JsonObject jo = (JsonObject) p.readValue(null);
        // Fallback is LinkedHashMap per loadType implementation
        assertEquals(LinkedHashMap.class, jo.getJavaType());
    }

    /* ----------------------------------------------------------------------
     * 5. skipWhitespaceRead – EOF handling with throwOnEof flag
     * ---------------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void testSkipWhitespaceReadThrowsOnEof() throws Exception {
        JsonParser p = parserFor("", new TestReadOptions());
        // Use reflection to invoke the private method
        java.lang.reflect.Method m = JsonParser.class.getDeclaredMethod("skipWhitespaceRead", boolean.class);
        m.setAccessible(true);
        m.invoke(p, true); // should throw because EOF reached prematurely
    }

    @Test
    public void testSkipWhitespaceReadReturnsMinusOneWhenNotThrowing() throws Exception {
        JsonParser p = parserFor("", new TestReadOptions());
        java.lang.reflect.Method m = JsonParser.class.getDeclaredMethod("skipWhitespaceRead", boolean.class);
        m.setAccessible(true);
        Object result = m.invoke(p, false);
        assertEquals(-1, result);
    }

    /* ----------------------------------------------------------------------
     * 6. Max parse depth – ensure exception when depth exceeded
     * ---------------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void testMaxParseDepthExceeded() throws Exception {
        // Create a JSON with nesting depth 3, but set maxDepth = 2
        String deepJson = "{\"a\":{\"b\":{\"c\":1}}}";
        TestReadOptions opts = new TestReadOptions();
        java.lang.reflect.Field f = TestReadOptions.class.getDeclaredField("maxDepth");
        f.setAccessible(true);
        f.set(opts, 2);
        JsonParser p = parserFor(deepJson, opts);
        p.readValue(null); // should hit depth limit
    }

    /* ----------------------------------------------------------------------
     * 7. readInteger & readFloatingPoint edge cases (big integer, big decimal)
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadBigIntegerWhenOptionEnabled() throws Exception {
        TestReadOptions opts = new TestReadOptions();
        // enable BigInteger handling via reflection
        java.lang.reflect.Field f = TestReadOptions.class.getDeclaredField("isIntegerTypeBigInteger");
        f.setAccessible(true);
        f.set(opts, true);
        JsonParser p = parserFor("123456789012345678901234567890", opts);
        Object v = p.readValue(null);
        assertTrue(v instanceof BigInteger);
        assertEquals(new BigInteger("123456789012345678901234567890"), v);
    }

    @Test
    public void testReadBigDecimalWhenOptionEnabled() throws Exception {
        TestReadOptions opts = new TestReadOptions();
        java.lang.reflect.Field f = TestReadOptions.class.getDeclaredField("isFloatingPointBigDecimal");
        f.setAccessible(true);
        f.set(opts, true);
        JsonParser p = parserFor("12345.67890", opts);
        Object v = p.readValue(null);
        assertTrue(v instanceof BigDecimal);
        assertEquals(new BigDecimal("12345.67890"), v);
    }

    /* ----------------------------------------------------------------------
     * 8. readString caching – verify that repeated strings are interned via cache
     * ---------------------------------------------------------------------- */

    @Test
    public void testStringCacheReturnsSameInstance() throws Exception {
        JsonParser p = parserFor("\"cached\" \"cached\"", new TestReadOptions());
        // First string
        Object first = p.readValue(null);
        // Skip whitespace between the two strings
        java.lang.reflect.Method skip = JsonParser.class.getDeclaredMethod("skipWhitespaceRead", boolean.class);
        skip.setAccessible(true);
        skip.invoke(p, true);
        // Second string
        Object second = p.readValue(null);
        assertSame(first, second);
    }
}
