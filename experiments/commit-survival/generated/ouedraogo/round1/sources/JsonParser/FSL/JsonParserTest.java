package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonParserTest {

    /* ----------------------------------------------------------------------
     * Helper classes – lightweight concrete implementations of the library
     * interfaces required to construct a JsonParser.
     * ---------------------------------------------------------------------- */

    /** Minimal ReadOptions implementation – all flags default to “off”. */
    private static class TestReadOptions implements ReadOptions {
        private final boolean allowNanAndInfinity;
        private final boolean integerBigInteger;
        private final boolean integerBoth;
        private final boolean floatingBigDecimal;
        private final boolean floatingBoth;
        private final int maxDepth;
        private final boolean failOnUnknownType;
        private final Class<?> unknownTypeClass;

        TestReadOptions(boolean allowNanAndInfinity,
                        boolean integerBigInteger,
                        boolean integerBoth,
                        boolean floatingBigDecimal,
                        boolean floatingBoth,
                        int maxDepth,
                        boolean failOnUnknownType,
                        Class<?> unknownTypeClass) {
            this.allowNanAndInfinity = allowNanAndInfinity;
            this.integerBigInteger = integerBigInteger;
            this.integerBoth = integerBoth;
            this.floatingBigDecimal = floatingBigDecimal;
            this.floatingBoth = floatingBoth;
            this.maxDepth = maxDepth;
            this.failOnUnknownType = failOnUnknownType;
            this.unknownTypeClass = unknownTypeClass;
        }

        // ------ flags used by JsonParser -----------------------------------
        @Override public boolean isAllowNanAndInfinity() { return allowNanAndInfinity; }
        @Override public boolean isIntegerTypeBigInteger() { return integerBigInteger; }
        @Override public boolean isIntegerTypeBoth() { return integerBoth; }
        @Override public boolean isFloatingPointBigDecimal() { return floatingBigDecimal; }
        @Override public boolean isFloatingPointBoth() { return floatingBoth; }
        @Override public int getMaxDepth() { return maxDepth; }

        // ------ flags that are not needed for the tests (return defaults) --
        @Override public boolean isFloatingPointDouble() { return true; }
        @Override public boolean isIntegerTypeLong() { return true; }
        @Override public ClassLoader getClassLoader() { return getClass().getClassLoader(); }
        @Override public boolean isFailOnUnknownType() { return failOnUnknownType; }
        @Override public Class<?> getUnknownTypeClass() { return unknownTypeClass; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getLruSize() { return 0; }
        @Override public String getTypeNameAlias(String typeName) { return null; }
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
    }

    /** Minimal ReferenceTracker – stores id → JsonObject mappings. */
    private static class TestReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(JsonObject jObj) { return null; }
        @Override public JsonObject get(Long l) { return map.get(l); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Minimal Resolver – only supplies the constructor arguments needed by JsonParser. */
    private static class TestResolver extends Resolver {
        private final ReadOptions readOptions;
        private final ReferenceTracker references;

        TestResolver(ReadOptions ro, ReferenceTracker rt) {
            super(ro, rt, null);
            this.readOptions = ro;
            this.references = rt;
        }

        @Override public ReadOptions getReadOptions() { return readOptions; }
        @Override public ReferenceTracker getReferences() { return references; }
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

    /** Helper to build a JsonParser with a given JSON string and options. */
    private JsonParser buildParser(String json, ReadOptions options) {
        FastReader fr = new FastReader(new StringReader(json));
        TestResolver resolver = new TestResolver(options, new TestReferenceTracker());
        return new JsonParser(fr, resolver);
    }

    /** Helper to invoke a private method via reflection. */
    private static Object invokePrivate(JsonParser parser, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = JsonParser.class.getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(parser, args);
    }

    /* ----------------------------------------------------------------------
     * 1. String parsing – normal, escaped characters and Unicode.
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadStringSimple() throws Exception {
        JsonParser parser = buildParser("\"hello\"", new TestReadOptions(false, false, false, false, false, 100, false, null));
        Object result = parser.readValue(null);
        assertEquals("hello", result);
    }

    @Test
    public void testReadStringEscapes() throws Exception {
        JsonParser parser = buildParser("\"line\\\\nbreak\"", new TestReadOptions(false, false, false, false, false, 100, false, null));
        Object result = parser.readValue(null);
        assertEquals("line\\nbreak", result);
    }

    @Test
    public void testReadStringUnicode() throws Exception {
        JsonParser parser = buildParser("\"\\u0041\\u0042\\u0043\"", new TestReadOptions(false, false, false, false, false, 100, false, null));
        Object result = parser.readValue(null);
        assertEquals("ABC", result);
    }

    /* ----------------------------------------------------------------------
     * 2. Number parsing – integers, negatives, floating point, big numbers,
     *    NaN / Infinity handling.
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadNumberInteger() throws Exception {
        JsonParser parser = buildParser("12345", new TestReadOptions(false, false, false, false, false, 100, false, null));
        Object result = parser.readValue(null);
        assertTrue(result instanceof Long);
        assertEquals(12345L, result);
    }

    @Test
    public void testReadNumberNegativeInteger() throws Exception {
        JsonParser parser = buildParser("-6789", new TestReadOptions(false, false, false, false, false, 100, false, null));
        Object result = parser.readValue(null);
        assertTrue(result instanceof Long);
        assertEquals(-6789L, result);
    }

    @Test
    public void testReadNumberFloatingPoint() throws Exception {
        JsonParser parser = buildParser("3.14159", new TestReadOptions(false, false, false, false, false, 100, false, null));
        Object result = parser.readValue(null);
        assertTrue(result instanceof Double);
        assertEquals(3.14159, (Double) result, 0.000001);
    }

    @Test
    public void testReadNumberBigInteger() throws Exception {
        // a number larger than Long.MAX_VALUE
        String big = "9223372036854775808"; // Long.MAX_VALUE + 1
        ReadOptions opts = new TestReadOptions(false, true, false, false, false, 100, false, null);
        JsonParser parser = buildParser(big, opts);
        Object result = parser.readValue(null);
        assertTrue(result instanceof BigInteger);
        assertEquals(new BigInteger(big), result);
    }

    @Test
    public void testReadNumberBigDecimal() throws Exception {
        String dec = "1234567890.12345678901234567890";
        ReadOptions opts = new TestReadOptions(false, false, false, true, false, 100, false, null);
        JsonParser parser = buildParser(dec, opts);
        Object result = parser.readValue(null);
        assertTrue(result instanceof BigDecimal);
        assertEquals(new BigDecimal(dec), result);
    }

    @Test
    public void testReadNumberNaNAndInfinityAllowed() throws Exception {
        ReadOptions opts = new TestReadOptions(true, false, false, false, false, 100, false, null);
        JsonParser parserNaN = buildParser("NaN", opts);
        Object nan = parserNaN.readValue(null);
        assertTrue(nan instanceof Double);
        assertTrue(Double.isNaN((Double) nan));

        JsonParser parserInf = buildParser("Infinity", opts);
        Object pos = parserInf.readValue(null);
        assertTrue(pos instanceof Double);
        assertEquals(Double.POSITIVE_INFINITY, (Double) pos, 0.0);

        JsonParser parserNegInf = buildParser("-Infinity", opts);
        Object neg = parserNegInf.readValue(null);
        assertTrue(neg instanceof Double);
        assertEquals(Double.NEGATIVE_INFINITY, (Double) neg, 0.0);
    }

    @Test(expected = JsonIoException.class)
    public void testReadNumberInvalidThrows() throws Exception {
        JsonParser parser = buildParser("12a34", new TestReadOptions(false, false, false, false, false, 100, false, null));
        parser.readValue(null); // should trigger an exception while reading the number
    }

    /* ----------------------------------------------------------------------
     * 3. Array parsing – plain array (no suggested type) and array with
     *    suggested component type (returns a JsonObject wrapper).
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadArrayPlain() throws Exception {
        JsonParser parser = buildParser("[1,2,3]", new TestReadOptions(false, false, false, false, false, 100, false, null));
        Object result = parser.readValue(Object[].class); // suggested type = Object[]
        assertTrue(result instanceof Object[]);
        Object[] arr = (Object[]) result;
        assertArrayEquals(new Long[]{1L, 2L, 3L}, arr);
    }

    @Test
    public void testReadArrayWithSuggestedComponentType() throws Exception {
        JsonParser parser = buildParser("[\"a\",\"b\"]", new TestReadOptions(false, false, false, false, false, 100, false, null));
        // ask for String[] – component type is String.class
        Object result = parser.readValue(String[].class);
        assertTrue(result instanceof JsonObject);
        JsonObject wrapper = (JsonObject) result;
        Object[] jsonArray = wrapper.getJsonArray();
        assertNotNull(jsonArray);
        assertArrayEquals(new String[]{"a", "b"}, jsonArray);
        // also verify the target array was created (type = String[])
        Object target = wrapper.getTarget();
        assertTrue(target.getClass().isArray());
        assertEquals(String.class, target.getClass().getComponentType());
    }

    /* ----------------------------------------------------------------------
     * 4. Object parsing – simple fields, @id handling, @type handling,
     *    and substitution of short names.
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadJsonObjectSimpleFields() throws Exception {
        String json = "{\"name\":\"Bob\",\"age\":30}";
        JsonParser parser = buildParser(json, new TestReadOptions(false, false, false, false, false, 100, false, null));
        Object result = parser.readValue(null);
        assertTrue(result instanceof JsonObject);
        JsonObject obj = (JsonObject) result;
        assertEquals("Bob", obj.get("name"));
        assertEquals(30L, obj.get("age"));
    }

    @Test
    public void testReadJsonObjectWithIdAndRef() throws Exception {
        // Build a JSON where an object has an @id and later a reference to it.
        String json = "{\"@id\":1,\"value\":\"first\"}{\"@ref\":1}";
        // Use a high max depth to avoid premature errors.
        ReadOptions opts = new TestReadOptions(false, false, false, false, false, 100, false, null);
        JsonParser parser = buildParser(json, opts);

        // First object – should be a JsonObject with id stored in the ReferenceTracker.
        Object first = parser.readValue(null);
        assertTrue(first instanceof JsonObject);
        JsonObject firstObj = (JsonObject) first;
        assertEquals("first", firstObj.get("value"));

        // Verify the reference tracker now contains the mapping.
        TestReferenceTracker tracker = (TestReferenceTracker) parser.references;
        assertEquals(1, tracker.size());
        assertSame(firstObj, tracker.get(1L));

        // Second object – a reference placeholder.
        Object second = parser.readValue(null);
        assertTrue(second instanceof JsonObject);
        JsonObject refObj = (JsonObject) second;
        // The placeholder should have its reference id set and be marked finished.
        assertTrue(refObj.isReference());
        assertEquals(Long.valueOf(1L), refObj.getReferenceId());
        assertTrue(refObj.isFinished());
    }

    @Test
    public void testReadJsonObjectWithTypeAlias() throws Exception {
        // Use a short name for @type (SHORT_TYPE) which should be substituted to "@type".
        String json = "{\"@type\":\"java.util.ArrayList\",\"items\":[1,2]}";
        JsonParser parser = buildParser(json, new TestReadOptions(false, false, false, false, false, 100, false, null));
        Object result = parser.readValue(null);
        assertTrue(result instanceof JsonObject);
        JsonObject obj = (JsonObject) result;

        // The parser should resolve the type to java.util.ArrayList.
        assertEquals(java.util.ArrayList.class, obj.getJavaType());

        // The "items" field should be present (short name "items" is already the full name).
        Object items = obj.get(JsonObject.ITEMS);
        assertTrue(items instanceof Object[]);
        Object[] arr = (Object[]) items;
        assertArrayEquals(new Long[]{1L, 2L}, arr);
    }

    /* ----------------------------------------------------------------------
     * 5. Error handling – malformed JSON should raise JsonIoException.
     * ---------------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void testReadStringUnterminatedThrows() throws Exception {
        JsonParser parser = buildParser("\"unterminated", new TestReadOptions(false, false, false, false, false, 100, false, null));
        parser.readValue(null);
    }

    @Test(expected = JsonIoException.class)
    public void testReadObjectMissingColonThrows() throws Exception {
        JsonParser parser = buildParser("{\"key\" \"value\"}", new TestReadOptions(false, false, false, false, false, 100, false, null));
        parser.readValue(null);
    }

    @Test(expected = JsonIoException.class)
    public void testReadObjectUnexpectedTokenThrows() throws Exception {
        JsonParser parser = buildParser("{\"key\":true false}", new TestReadOptions(false, false, false, false, false, 100, false, null));
        parser.readValue(null);
    }
}
