package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser.ParserNumberCache;
import com.cedarsoftware.io.JsonParser.ParserStringCache;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.FastReader;
import org.junit.Test;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

import static org.junit.Assert.*;

public class JsonParserTest {

    /* --------------------------------------------------------------
     * Simple concrete implementations of library interfaces needed
     * for the tests.  They implement only the behaviour required by
     * JsonParser for the test scenarios.
     * -------------------------------------------------------------- */
    private static class SimpleReadOptions implements ReadOptions {
        private final boolean allowNan;
        private final boolean bigInteger;
        private final boolean bigDecimal;
        private final int maxDepth;

        SimpleReadOptions(boolean allowNan, boolean bigInteger, boolean bigDecimal, int maxDepth) {
            this.allowNan = allowNan;
            this.bigInteger = bigInteger;
            this.bigDecimal = bigDecimal;
            this.maxDepth = maxDepth;
        }

        @Override public boolean isFloatingPointDouble() { return true; }
        @Override public boolean isFloatingPointBigDecimal() { return bigDecimal; }
        @Override public boolean isFloatingPointBoth() { return false; }
        @Override public boolean isIntegerTypeLong() { return true; }
        @Override public boolean isIntegerTypeBigInteger() { return bigInteger; }
        @Override public boolean isIntegerTypeBoth() { return false; }
        @Override public boolean isAllowNanAndInfinity() { return allowNan; }
        @Override public ClassLoader getClassLoader() { return Thread.currentThread().getContextClassLoader(); }
        @Override public boolean isFailOnUnknownType() { return false; }
        @Override public Class<?> getUnknownTypeClass() { return null; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getMaxDepth() { return maxDepth; }
        @Override public int getLruSize() { return 0; }
        @Override public String getTypeNameAlias(String typeName) { return null; }
        @Override public boolean isClassCoerced(Class<?> clazz) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return null; }
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return true; }
        @Override public boolean isReturningJavaObjects() { return false; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return Collections.emptyMap(); }
        @Override public void clearCaches() {}
        @Override public Map<String, java.lang.reflect.Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    private static class SimpleReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) { return map.get(id); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    private static class SimpleResolver extends Resolver {
        SimpleResolver(ReadOptions ro, ReferenceTracker rt) {
            super(ro, rt, null);
        }

        @Override public <T> T toJavaObjects(JsonObject rootObj, Type rootType) { return null; }
        @Override public <T> T traverseJsonObject(JsonObject root) { return null; }
        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, Type compType) { return o; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override protected void traverseMap(JsonObject jsonObj) {}
        @Override protected void traverseSpecificType(JsonObject jsonObj) {}
        @Override protected void traverseObject(JsonObject jsonObj) {}
        @Override public SealedSupplier getSealedSupplier() { return null; }
        @Override public void push(JsonObject jsonObject) {}
        @Override public boolean valueToTarget(JsonObject jsonObject) { return false; }
        @Override protected void setArrayElement(Object array, int index, Object element) {}
        @Override public Object resolveArray(Type suggestedType, List<Object> list) {
            // For the purpose of the tests we simply return the list itself.
            return list;
        }
    }

    /* --------------------------------------------------------------
     * Helper to create a JsonParser instance for a JSON string.
     * -------------------------------------------------------------- */
    private JsonParser parserFor(String json, ReadOptions options) throws IOException {
        Reader r = new StringReader(json);
        FastReader fast = new FastReader(r);
        SimpleResolver resolver = new SimpleResolver(options, new SimpleReferenceTracker());
        return new JsonParser(fast, resolver);
    }

    /* --------------------------------------------------------------
     * 1. Basic value parsing tests
     * -------------------------------------------------------------- */
    @Test
    public void testReadSimpleString() throws Exception {
        JsonParser p = parserFor("\"hello world\"", new SimpleReadOptions(false, false, false, 10));
        Object v = p.readValue(null);
        assertEquals("hello world", v);
    }

    @Test
    public void testReadStringEscapes() throws Exception {
        JsonParser p = parserFor("\"line\\nbreak\\t tab\"", new SimpleReadOptions(false, false, false, 10));
        String s = (String) p.readValue(null);
        assertEquals("line\nbreak\t tab", s);
    }

    @Test
    public void testReadStringUnicodeAndSurrogate() throws Exception {
        // Unicode characters: A, ß, 東 and 😀 (surrogate pair)
        String json = "\"A\\u00DF\\u6771\\uD83D\\uDE00\"";
        JsonParser p = parserFor(json, new SimpleReadOptions(false, false, false, 10));
        String s = (String) p.readValue(null);
        assertEquals("Aß東😀", s);
    }

    @Test
    public void testReadNumberInteger() throws Exception {
        JsonParser p = parserFor("12345", new SimpleReadOptions(false, false, false, 10));
        Number n = (Number) p.readValue(null);
        assertTrue(n instanceof Long);
        assertEquals(12345L, n.longValue());
    }

    @Test
    public void testReadNumberNegativeInteger() throws Exception {
        JsonParser p = parserFor("-42", new SimpleReadOptions(false, false, false, 10));
        Number n = (Number) p.readValue(null);
        assertTrue(n instanceof Long);
        assertEquals(-42L, n.longValue());
    }

    @Test
    public void testReadNumberFloat() throws Exception {
        JsonParser p = parserFor("3.1415", new SimpleReadOptions(false, false, false, 10));
        Number n = (Number) p.readValue(null);
        assertTrue(n instanceof Double);
        assertEquals(3.1415, n.doubleValue(), 0.000001);
    }

    @Test
    public void testReadNumberBigIntegerWhenEnabled() throws Exception {
        // number larger than Long.MAX_VALUE
        String big = "9223372036854775808"; // Long.MAX_VALUE + 1
        JsonParser p = parserFor(big, new SimpleReadOptions(false, true, false, 10));
        Number n = (Number) p.readValue(null);
        assertTrue(n instanceof BigInteger);
        assertEquals(new BigInteger(big), n);
    }

    @Test
    public void testReadNumberBigDecimalWhenEnabled() throws Exception {
        String bigDec = "12345678901234567890.123456789";
        JsonParser p = parserFor(bigDec, new SimpleReadOptions(false, false, true, 10));
        Number n = (Number) p.readValue(null);
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal(bigDec), n);
    }

    @Test
    public void testReadNaNAndInfinityAllowed() throws Exception {
        SimpleReadOptions opts = new SimpleReadOptions(true, false, false, 10);
        JsonParser pNaN = parserFor("NaN", opts);
        Number nNaN = (Number) pNaN.readValue(null);
        assertTrue(Double.isNaN(nNaN.doubleValue()));

        JsonParser pInf = parserFor("Infinity", opts);
        Number nInf = (Number) pInf.readValue(null);
        assertTrue(Double.isInfinite(nInf.doubleValue()));
        assertEquals(Double.POSITIVE_INFINITY, nInf.doubleValue(), 0);

        JsonParser pNegInf = parserFor("-Infinity", opts);
        Number nNegInf = (Number) pNegInf.readValue(null);
        assertEquals(Double.NEGATIVE_INFINITY, nNegInf.doubleValue(), 0);
    }

    /* --------------------------------------------------------------
     * 2. Array parsing
     * -------------------------------------------------------------- */
    @Test
    public void testReadSimpleArray() throws Exception {
        JsonParser p = parserFor("[1,2,3]", new SimpleReadOptions(false, false, false, 10));
        Object result = p.readValue(null);
        assertTrue(result instanceof List);
        List<?> list = (List<?>) result;
        assertEquals(Arrays.asList(1L, 2L, 3L), list);
    }

    @Test
    public void testReadEmptyArray() throws Exception {
        JsonParser p = parserFor("[]", new SimpleReadOptions(false, false, false, 10));
        Object result = p.readValue(null);
        // EMPTY_ARRAY is a sentinel JsonObject; compare by identity
        assertSame(JsonParser.EMPTY_ARRAY, result);
    }

    /* --------------------------------------------------------------
     * 3. Object parsing
     * -------------------------------------------------------------- */
    @Test
    public void testReadSimpleObject() throws Exception {
        JsonParser p = parserFor("{\"a\":true,\"b\":null,\"c\":5}", new SimpleReadOptions(false, false, false, 10));
        JsonObject obj = (JsonObject) p.readValue(null);
        assertEquals(true, obj.get("a"));
        assertNull(obj.get("b"));
        assertEquals(5L, obj.get("c"));
    }

    @Test
    public void testReadObjectWithIdAndReference() throws Exception {
        // First object with @id
        String json = "{\"@id\":1,\"value\":42}";
        SimpleReferenceTracker tracker = new SimpleReferenceTracker();
        SimpleResolver resolver = new SimpleResolver(new SimpleReadOptions(false, false, false, 10), tracker);
        FastReader fast = new FastReader(new StringReader(json));
        JsonParser p = new JsonParser(fast, resolver);
        JsonObject obj = (JsonObject) p.readValue(null);
        assertEquals(1L, obj.getId());

        // Verify that the reference tracker contains the object
        assertSame(obj, tracker.get(1L));
    }

    @Test
    public void testReadObjectWithEnumAndItems() throws Exception {
        // Simplified enum representation – we only check that the type and items are stored.
        String json = "{\"@enum\":\"com.example.TestEnum\",\"@items\":[\"ONE\",\"TWO\"]}";
        JsonParser p = parserFor(json, new SimpleReadOptions(false, false, false, 10));
        JsonObject obj = (JsonObject) p.readValue(null);
        assertEquals("com.example.TestEnum", obj.getTypeString());
        assertArrayEquals(new Object[]{"ONE", "TWO"}, obj.getItems());
    }

    /* --------------------------------------------------------------
     * 4. Edge‑case & error handling
     * -------------------------------------------------------------- */
    @Test(expected = JsonIoException.class)
    public void testMaximumDepthExceeded() throws Exception {
        // Create a JSON with nesting deeper than allowed (maxDepth = 2)
        String deep = "{\"a\":{\"b\":{\"c\":123}}}";
        JsonParser p = parserFor(deep, new SimpleReadOptions(false, false, false, 2));
        p.readValue(null); // should throw
    }

    @Test(expected = JsonIoException.class)
    public void testInvalidToken() throws Exception {
        // Misspelled true token
        JsonParser p = parserFor("tru", new SimpleReadOptions(false, false, false, 10));
        p.readValue(null);
    }

    @Test(expected = JsonIoException.class)
    public void testUnexpectedEOFInString() throws Exception {
        JsonParser p = parserFor("\"unterminated string", new SimpleReadOptions(false, false, false, 10));
        p.readValue(null);
    }

    @Test(expected = JsonIoException.class)
    public void testInvalidEscapeSequence() throws Exception {
        JsonParser p = parserFor("\"bad\\xescape\"", new SimpleReadOptions(false, false, false, 10));
        p.readValue(null);
    }

    @Test(expected = JsonIoException.class)
    public void testLoadIdWithNonNumber() throws Exception {
        // @id must be a number; provide a string to trigger error path
        JsonParser p = parserFor("{\"@id\":\"notANumber\"}", new SimpleReadOptions(false, false, false, 10));
        p.readValue(null);
    }

    @Test(expected = JsonIoException.class)
    public void testLoadRefWithNonNumber() throws Exception {
        JsonParser p = parserFor("{\"@ref\":\"oops\"}", new SimpleReadOptions(false, false, false, 10));
        p.readValue(null);
    }

    @Test(expected = JsonIoException.class)
    public void testLoadEnumWithNonString() throws Exception {
        JsonParser p = parserFor("{\"@enum\":123}", new SimpleReadOptions(false, false, false, 10));
        p.readValue(null);
    }

    @Test(expected = JsonIoException.class)
    public void testLoadItemsWithNonArray() throws Exception {
        JsonParser p = parserFor("{\"@items\":123}", new SimpleReadOptions(false, false, false, 10));
        p.readValue(null);
    }

    @Test(expected = JsonIoException.class)
    public void testLoadKeysWithNonArray() throws Exception {
        JsonParser p = parserFor("{\"@keys\":true}", new SimpleReadOptions(false, false, false, 10));
        p.readValue(null);
    }

    /* --------------------------------------------------------------
     * 5. Cache behaviour (basic verification)
     * -------------------------------------------------------------- */
    @Test
    public void testStringCacheReusesInstance() throws Exception {
        JsonParser p = parserFor("\"ab\"", new SimpleReadOptions(false, false, false, 10));
        String first = (String) p.readValue(null);
        // The cache for strings of length <=2 should intern the value
        assertSame(first, first.intern());
    }

    @Test
    public void testNumberCacheReusesInstance() throws Exception {
        JsonParser p = parserFor("7", new SimpleReadOptions(false, false, false, 10));
        Number first = (Number) p.readValue(null);
        Number second = (Number) p.readValue(null);
        // Both instances should be the same cached object
        assertSame(first, second);
    }
}
