package com.cedarsoftware.io;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.util.FastReader;
import org.junit.Test;

import java.io.StringReader;
import java.lang.reflect.Type;
import java.math.BigInteger;
import java.util.*;

import static org.junit.Assert.*;

public class JsonParserTest {

    /** Simple implementation of {@link ReadOptions} that returns deterministic values. */
    private static class SimpleReadOptions implements ReadOptions {
        private final boolean allowNanAndInfinity;
        private final boolean integerBigInteger;
        private final boolean integerBoth;
        private final int maxDepth;

        SimpleReadOptions(boolean allowNanAndInfinity, boolean integerBigInteger, boolean integerBoth, int maxDepth) {
            this.allowNanAndInfinity = allowNanAndInfinity;
            this.integerBigInteger = integerBigInteger;
            this.integerBoth = integerBoth;
            this.maxDepth = maxDepth;
        }

        @Override public boolean isFloatingPointDouble() { return false; }
        @Override public boolean isFloatingPointBigDecimal() { return false; }
        @Override public boolean isFloatingPointBoth() { return false; }
        @Override public boolean isIntegerTypeLong() { return true; }
        @Override public boolean isIntegerTypeBigInteger() { return integerBigInteger; }
        @Override public boolean isIntegerTypeBoth() { return integerBoth; }
        @Override public boolean isAllowNanAndInfinity() { return allowNanAndInfinity; }
        @Override public ClassLoader getClassLoader() { return Thread.currentThread().getContextClassLoader(); }
        @Override public boolean isFailOnUnknownType() { return false; }
        @Override public Class<?> getUnknownTypeClass() { return null; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getMaxDepth() { return maxDepth; }
        @Override public int getLruSize() { return 1024; }
        @Override public String getTypeNameAlias(String typeName) { return null; }
        @Override public boolean isClassCoerced(Class<?> clazz) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return null; }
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

    /** Minimal {@link ReferenceTracker} implementation backed by a HashMap. */
    private static class SimpleReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) { return map.get(id); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Concrete {@link Resolver} that satisfies the abstract contract with no‑op behaviour. */
    private static class SimpleResolver extends Resolver {
        SimpleResolver(ReadOptions ro, ReferenceTracker rt, Converter conv) {
            super(ro, rt, conv);
        }

        @Override public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object readWithFactoryIfExists(Object o, Type compType) { return o; }

        @Override protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object resolveArray(Type suggestedType, List<Object> list) {
            // For the purpose of the tests we simply return the list itself.
            return list;
        }

        @Override public <T> T toJavaObjects(JsonObject rootObj, Type rootType) { return null; }

        @Override public <T> T traverseJsonObject(JsonObject root) { return null; }

        @Override protected void traverseSpecificType(JsonObject jsonObj) {}

        @Override protected void traverseObject(JsonObject jsonObj) {}

        @Override protected void traverseMap(JsonObject jsonObj) {}

        @Override public boolean valueToTarget(JsonObject jsonObject) { return false; }

        @Override protected void setArrayElement(Object array, int index, Object element) {}

        @Override public SealedSupplier getSealedSupplier() { return null; }

        @Override public void push(JsonObject jsonObject) {}

        @Override protected void cleanup() {}
    }

    /** Helper to create a fresh parser for a given JSON string. */
    private JsonParser parserFor(String json, ReadOptions options) {
        FastReader reader = new FastReader(new StringReader(json));
        SimpleReferenceTracker tracker = new SimpleReferenceTracker();
        SimpleResolver resolver = new SimpleResolver(options, tracker, null);
        return new JsonParser(reader, resolver);
    }

    @Test
    public void testReadSimpleInteger() throws Exception {
        JsonParser parser = parserFor("123", new SimpleReadOptions(false, false, false, 10));
        Object val = parser.readValue(null);
        assertTrue(val instanceof Long);
        assertEquals(123L, val);
    }

    @Test
    public void testReadNegativeIntegerAndCache() throws Exception {
        JsonParser parser = parserFor("-1", new SimpleReadOptions(false, false, false, 10));
        Object first = parser.readValue(null);
        Object second = parser.readValue(null);
        assertTrue(first instanceof Long);
        assertEquals(-1L, first);
        // The static cache holds -1L, therefore the two results must be the same instance.
        assertSame(first, second);
    }

    @Test
    public void testReadBigIntegerWhenEnabled() throws Exception {
        SimpleReadOptions opts = new SimpleReadOptions(false, true, false, 10);
        JsonParser parser = parserFor("123456789012345678901234567890", opts);
        Object val = parser.readValue(null);
        assertTrue(val instanceof BigInteger);
        assertEquals(new BigInteger("123456789012345678901234567890"), val);
    }

    @Test
    public void testReadFloatingPointNumber() throws Exception {
        JsonParser parser = parserFor("12.34", new SimpleReadOptions(false, false, false, 10));
        Object val = parser.readValue(null);
        assertTrue(val instanceof Double);
        assertEquals(12.34, (Double) val, 0.000001);
    }

    @Test
    public void testReadScientificNotation() throws Exception {
        JsonParser parser = parserFor("1e3", new SimpleReadOptions(false, false, false, 10));
        Object val = parser.readValue(null);
        assertTrue(val instanceof Double);
        assertEquals(1000.0, (Double) val, 0.000001);
    }

    @Test
    public void testReadNaNAndInfinityWhenAllowed() throws Exception {
        SimpleReadOptions opts = new SimpleReadOptions(true, false, false, 10);
        JsonParser parserNaN = parserFor("NaN", opts);
        Object nan = parserNaN.readValue(null);
        assertTrue(nan instanceof Double);
        assertTrue(Double.isNaN((Double) nan));

        JsonParser parserInf = parserFor("-Infinity", opts);
        Object inf = parserInf.readValue(null);
        assertTrue(inf instanceof Double);
        assertEquals(Double.NEGATIVE_INFINITY, (Double) inf, 0.0);
    }

    @Test
    public void testReadSimpleStringAndInterning() throws Exception {
        JsonParser parser = parserFor("\"a\"", new SimpleReadOptions(false, false, false, 10));
        Object val = parser.readValue(null);
        assertTrue(val instanceof String);
        // Length <=2 strings are interned, therefore reference equality with literal works.
        assertSame("a", val);
    }

    @Test
    public void testReadStringWithEscapes() throws Exception {
        JsonParser parser = parserFor("\"line\\nbreak\\tend\"", new SimpleReadOptions(false, false, false, 10));
        Object val = parser.readValue(null);
        assertTrue(val instanceof String);
        assertEquals("line\nbreak\tend", val);
    }

    @Test
    public void testReadUnicodeEscape() throws Exception {
        JsonParser parser = parserFor("\"\\u0041\\u0062\"", new SimpleReadOptions(false, false, false, 10));
        Object val = parser.readValue(null);
        assertTrue(val instanceof String);
        assertEquals("Ab", val);
    }

    @Test
    public void testReadSurrogatePair() throws Exception {
        // U+1D11E (musical symbol G clef) => high surrogate \uD834 low surrogate \uDD1E
        JsonParser parser = parserFor("\"\\uD834\\uDD1E\"", new SimpleReadOptions(false, false, false, 10));
        Object val = parser.readValue(null);
        assertTrue(val instanceof String);
        String s = (String) val;
        assertEquals(2, s.length());
        int codePoint = s.codePointAt(0);
        assertEquals(0x1D11E, codePoint);
    }

    @Test
    public void testReadJsonObjectWithIdAndField() throws Exception {
        String json = "{\"@id\":5,\"foo\":\"bar\"}";
        JsonParser parser = parserFor(json, new SimpleReadOptions(false, false, false, 10));
        Object obj = parser.readValue(null);
        assertTrue(obj instanceof JsonObject);
        JsonObject jObj = (JsonObject) obj;
        assertEquals("bar", jObj.get("foo"));
        // The @id field should have been stored in the JsonObject
        assertEquals(5L, jObj.getId());
    }

    @Test
    public void testReadJsonObjectWithRef() throws Exception {
        String json = "{\"@ref\":10}";
        JsonParser parser = parserFor(json, new SimpleReadOptions(false, false, false, 10));
        Object obj = parser.readValue(null);
        assertTrue(obj instanceof JsonObject);
        JsonObject jObj = (JsonObject) obj;
        assertEquals(Long.valueOf(10L), jObj.getReferenceId());
    }

    @Test
    public void testReadArrayAndResolverIntegration() throws Exception {
        String json = "[1,2,3]";
        JsonParser parser = parserFor(json, new SimpleReadOptions(false, false, false, 10));
        Object result = parser.readValue(null);
        assertTrue(result instanceof List);
        List<?> list = (List<?>) result;
        assertEquals(Arrays.asList(1L, 2L, 3L), list);
    }

    @Test(expected = JsonIoException.class)
    public void testErrorOnInvalidToken() throws Exception {
        // Invalid token "tru" (missing 'e')
        JsonParser parser = parserFor("tru", new SimpleReadOptions(false, false, false, 10));
        parser.readValue(null);
    }
}
