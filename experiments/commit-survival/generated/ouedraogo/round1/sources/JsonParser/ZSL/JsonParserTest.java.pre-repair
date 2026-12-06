package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.FastReader;
import org.junit.Test;

import java.io.StringReader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonParserTest {

    /* ----------------------------------------------------------------------
     * Helper implementations required to instantiate JsonParser.
     * ---------------------------------------------------------------------- */

    /** Minimal ReadOptions implementation for the tests. */
    private static class SimpleReadOptions implements ReadOptions {
        private final boolean allowNanAndInfinity;
        private final int maxDepth;
        private final boolean integerBigInteger;
        private final boolean floatingPointBigDecimal;
        private final boolean floatingPointBoth;
        private final boolean integerBoth;
        private final Map<String, String> typeAliases = new HashMap<>();

        SimpleReadOptions(boolean allowNanAndInfinity,
                          int maxDepth,
                          boolean integerBigInteger,
                          boolean floatingPointBigDecimal,
                          boolean floatingPointBoth,
                          boolean integerBoth) {
            this.allowNanAndInfinity = allowNanAndInfinity;
            this.maxDepth = maxDepth;
            this.integerBigInteger = integerBigInteger;
            this.floatingPointBigDecimal = floatingPointBigDecimal;
            this.floatingPointBoth = floatingPointBoth;
            this.integerBoth = integerBoth;
        }

        void addAlias(String original, String alias) {
            typeAliases.put(original, alias);
        }

        @Override public boolean isFloatingPointDouble() { return true; }
        @Override public boolean isFloatingPointBigDecimal() { return floatingPointBigDecimal; }
        @Override public boolean isFloatingPointBoth() { return floatingPointBoth; }
        @Override public boolean isIntegerTypeLong() { return true; }
        @Override public boolean isIntegerTypeBigInteger() { return integerBigInteger; }
        @Override public boolean isIntegerTypeBoth() { return integerBoth; }
        @Override public boolean isAllowNanAndInfinity() { return allowNanAndInfinity; }
        @Override public ClassLoader getClassLoader() { return getClass().getClassLoader(); }
        @Override public boolean isFailOnUnknownType() { return false; }
        @Override public Class<?> getUnknownTypeClass() { return null; }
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
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return new HashMap<>(); }
        @Override public void clearCaches() {}
        @Override public Map<String, java.lang.reflect.Field> getDeepDeclaredFields(Class<?> c) { return new HashMap<>(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** Minimal ReferenceTracker implementation. */
    private static class SimpleReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(JsonObject jObj) { return null; }
        @Override public JsonObject get(Long jObj) { return map.get(jObj); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Minimal Resolver concrete subclass – only the methods used by JsonParser are needed. */
    private static class TestResolver extends Resolver {
        private final SimpleReadOptions readOptions;
        private final SimpleReferenceTracker referenceTracker;

        TestResolver(SimpleReadOptions readOptions, SimpleReferenceTracker referenceTracker) {
            super(readOptions, referenceTracker, null);
            this.readOptions = readOptions;
            this.referenceTracker = referenceTracker;
        }

        @Override public ReadOptions getReadOptions() { return readOptions; }
        @Override public ReferenceTracker getReferences() { return referenceTracker; }
        @Override public Converter getConverter() { return null; }
        @Override public <T> T toJavaObjects(JsonObject rootObj, Class<T> root) { return null; }
        @Override public <T> T traverseJsonObject(JsonObject root) { return null; }
        @Override public void traverseSpecificType(JsonObject jsonObj) {}
        @Override public SealedSupplier getSealedSupplier() { return null; }
        @Override public void push(JsonObject jsonObject) {}
        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return o; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {}
        @Override protected void cleanup() {}
        @Override protected void traverseMap(JsonObject jsonObj) {}
        @Override public boolean valueToTarget(JsonObject jsonObject) { return false; }
        @Override public boolean isConvertable(Class<?> type) { return false; }
    }

    /** Helper to create a JsonParser from a JSON string and a given ReadOptions configuration. */
    private JsonParser parserFor(String json, SimpleReadOptions opts) {
        FastReader fr = new FastReader(new StringReader(json));
        TestResolver resolver = new TestResolver(opts, new SimpleReferenceTracker());
        return new JsonParser(fr, resolver);
    }

    /* ----------------------------------------------------------------------
     * Tests for readString (including escapes and Unicode)
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadSimpleString() throws Exception {
        JsonParser parser = parserFor("\"hello world\"", new SimpleReadOptions(false, 100, false, false, false, false));
        Object result = parser.readValue(null);
        assertEquals("hello world", result);
    }

    @Test
    public void testReadEscapedString() throws Exception {
        JsonParser parser = parserFor("\"line\\nbreak\\tTab\\u0041\"", new SimpleReadOptions(false, 100, false, false, false, false));
        Object result = parser.readValue(null);
        assertEquals("line\nbreak\tTabA", result);
    }

    @Test
    public void testReadEmptyString() throws Exception {
        JsonParser parser = parserFor("\"\"", new SimpleReadOptions(false, 100, false, false, false, false));
        Object result = parser.readValue(null);
        assertEquals("", result);
    }

    @Test(expected = JsonIoException.class)
    public void testReadStringWithTrailingDataThrows() throws Exception {
        // Valid string followed by non‑whitespace should cause an EOF‑expected error.
        JsonParser parser = parserFor("\"test\" extra", new SimpleReadOptions(false, 100, false, false, false, false));
        parser.readValue(null);
    }

    /* ----------------------------------------------------------------------
     * Tests for readNumber (integers, floats, big numbers, NaN/Infinity)
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadIntegerNumber() throws Exception {
        JsonParser parser = parserFor("12345", new SimpleReadOptions(false, 100, false, false, false, false));
        Object result = parser.readValue(null);
        assertTrue(result instanceof Long);
        assertEquals(12345L, result);
    }

    @Test
    public void testReadNegativeInteger() throws Exception {
        JsonParser parser = parserFor("-42", new SimpleReadOptions(false, 100, false, false, false, false));
        Object result = parser.readValue(null);
        assertTrue(result instanceof Long);
        assertEquals(-42L, result);
    }

    @Test
    public void testReadFloatingPointNumber() throws Exception {
        JsonParser parser = parserFor("3.1415", new SimpleReadOptions(false, 100, false, false, false, false));
        Object result = parser.readValue(null);
        assertTrue(result instanceof Double);
        assertEquals(3.1415, (Double) result, 0.000001);
    }

    @Test
    public void testReadScientificNotation() throws Exception {
        JsonParser parser = parserFor("1e3", new SimpleReadOptions(false, 100, false, false, false, false));
        Object result = parser.readValue(null);
        assertTrue(result instanceof Double);
        assertEquals(1000.0, (Double) result, 0.0);
    }

    @Test
    public void testReadBigIntegerWhenEnabled() throws Exception {
        SimpleReadOptions opts = new SimpleReadOptions(false, 100, true, false, false, false);
        // Number larger than Long.MAX_VALUE
        String bigNum = "9223372036854775808"; // Long.MAX_VALUE + 1
        JsonParser parser = parserFor(bigNum, opts);
        Object result = parser.readValue(null);
        assertTrue(result instanceof BigInteger);
        assertEquals(new BigInteger(bigNum), result);
    }

    @Test
    public void testReadBigDecimalWhenEnabled() throws Exception {
        SimpleReadOptions opts = new SimpleReadOptions(false, 100, false, true, false, false);
        String bdStr = "0.12345678901234567890";
        JsonParser parser = parserFor(bdStr, opts);
        Object result = parser.readValue(null);
        assertTrue(result instanceof BigDecimal);
        assertEquals(new BigDecimal(bdStr), result);
    }

    @Test
    public void testReadNaNAndInfinityWhenAllowed() throws Exception {
        SimpleReadOptions opts = new SimpleReadOptions(true, 100, false, false, false, false);
        JsonParser parserNaN = parserFor("NaN", opts);
        Object nan = parserNaN.readValue(null);
        assertTrue(nan instanceof Double);
        assertTrue(Double.isNaN((Double) nan));

        JsonParser parserInf = parserFor("Infinity", opts);
        Object inf = parserInf.readValue(null);
        assertTrue(inf instanceof Double);
        assertEquals(Double.POSITIVE_INFINITY, (Double) inf, 0.0);

        JsonParser parserNegInf = parserFor("-Infinity", opts);
        Object ninf = parserNegInf.readValue(null);
        assertTrue(ninf instanceof Double);
        assertEquals(Double.NEGATIVE_INFINITY, (Double) ninf, 0.0);
    }

    @Test(expected = JsonIoException.class)
    public void testReadInvalidNumberThrows() throws Exception {
        JsonParser parser = parserFor("123abc", new SimpleReadOptions(false, 100, false, false, false, false));
        parser.readValue(null);
    }

    /* ----------------------------------------------------------------------
     * Tests for literals true / false / null via readToken
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadTrueLiteral() throws Exception {
        JsonParser parser = parserFor("true", new SimpleReadOptions(false, 100, false, false, false, false));
        Object result = parser.readValue(null);
        assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testReadFalseLiteral() throws Exception {
        JsonParser parser = parserFor("false", new SimpleReadOptions(false, 100, false, false, false, false));
        Object result = parser.readValue(null);
        assertEquals(Boolean.FALSE, result);
    }

    @Test
    public void testReadNullLiteral() throws Exception {
        JsonParser parser = parserFor("null", new SimpleReadOptions(false, 100, false, false, false, false));
        Object result = parser.readValue(null);
        assertNull(result);
    }

    /* ----------------------------------------------------------------------
     * Tests for JSON objects, including @type, @id, @ref and field handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadSimpleObject() throws Exception {
        String json = "{\"name\":\"Alice\",\"age\":30}";
        JsonParser parser = parserFor(json, new SimpleReadOptions(false, 100, false, false, false, false));
        Object result = parser.readValue(null);
        assertTrue(result instanceof JsonObject);
        JsonObject obj = (JsonObject) result;
        assertEquals("Alice", obj.get("name"));
        assertEquals(30L, obj.get("age"));
    }

    @Test
    public void testReadObjectWithTypeField() throws Exception {
        String json = "{\"@type\":\"java.lang.String\",\"value\":\"typed\"}";
        JsonParser parser = parserFor(json, new SimpleReadOptions(false, 100, false, false, false, false));
        JsonObject obj = (JsonObject) parser.readValue(null);
        assertEquals(String.class, obj.getJavaType());
        assertEquals("typed", obj.get("value"));
    }

    @Test
    public void testReadObjectWithIdAndRef() throws Exception {
        SimpleReadOptions opts = new SimpleReadOptions(false, 100, false, false, false, false);
        SimpleReferenceTracker tracker = new SimpleReferenceTracker();
        TestResolver resolver = new TestResolver(opts, tracker);
        String json = "{\"@id\":10,\"name\":\"Bob\"}{\"@ref\":10}";
        FastReader fr = new FastReader(new StringReader(json));
        JsonParser parser = new JsonParser(fr, resolver);

        // First object – should be stored in reference tracker.
        JsonObject first = (JsonObject) parser.readValue(null);
        assertEquals(10L, first.getId());
        assertEquals("Bob", first.get("name"));
        assertEquals(1, tracker.size());
        assertSame(first, tracker.get(10L));

        // Second object – a reference.
        JsonObject second = (JsonObject) parser.readValue(null);
        assertTrue(second.isReference());
        assertEquals(10L, (long) second.getReferenceId());
        assertTrue(second.isFinished());
    }

    @Test
    public void testReadObjectWithShortAliasesAreSubstituted() throws Exception {
        // Short forms like "@i" should be mapped to "@id"
        String json = "{\"@i\":5,\"@t\":\"java.lang.Integer\",\"@v\":123}";
        JsonParser parser = parserFor(json, new SimpleReadOptions(false, 100, false, false, false, false));
        JsonObject obj = (JsonObject) parser.readValue(null);
        // After substitution, the parser should have set id and java type.
        assertEquals(5L, obj.getId());
        assertEquals(Integer.class, obj.getJavaType());
        // The value field is stored under its literal name.
        assertEquals(123L, obj.get("@v"));
    }

    /* ----------------------------------------------------------------------
     * Tests for arrays – plain Object[] and JsonObject-wrapped array
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadArrayToObjectArray() throws Exception {
        String json = "[1,2,3]";
        JsonParser parser = parserFor(json, new SimpleReadOptions(false, 100, false, false, false, false));
        Object result = parser.readValue(null);
        assertTrue(result instanceof Object[]);
        Object[] arr = (Object[]) result;
        assertArrayEquals(new Object[]{1L, 2L, 3L}, arr);
    }

    @Test
    public void testReadArrayWithSuggestedComponentType() throws Exception {
        // Passing Integer[].class makes the parser return a JsonObject that wraps the array.
        String json = "[10,20]";
        JsonParser parser = parserFor(json, new SimpleReadOptions(false, 100, false, false, false, false));
        Object result = parser.readValue(Integer[].class);
        assertTrue(result instanceof JsonObject);
        JsonObject wrapper = (JsonObject) result;
        Object[] inner = wrapper.getJsonArray();
        assertEquals(2, inner.length);
        assertEquals(10L, inner[0]);
        assertEquals(20L, inner[1]);
        // The target array should be an Integer[] instance.
        assertTrue(wrapper.getTarget() instanceof Integer[]);
    }

    /* ----------------------------------------------------------------------
     * Tests for depth limiting and whitespace skipping
     * ---------------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void testMaximumDepthExceeded() throws Exception {
        // Set max depth to 0 – the very first object read should exceed it.
        SimpleReadOptions opts = new SimpleReadOptions(false, 0, false, false, false, false);
        JsonParser parser = parserFor("{\"a\":{}}", opts);
        parser.readValue(null);
    }

    @Test
    public void testSkipWhitespaceReadHandlesLeadingWhitespace() throws Exception {
        String json = "   \n\t  \"spaced\"   ";
        JsonParser parser = parserFor(json, new SimpleReadOptions(false, 100, false, false, false, false));
        Object result = parser.readValue(null);
        assertEquals("spaced", result);
    }

    /* ----------------------------------------------------------------------
     * Tests for error handling – ensure messages contain line/col info.
     * ---------------------------------------------------------------------- */

    @Test
    public void testErrorMessageContainsLocation() {
        try {
            JsonParser parser = parserFor("{\"unclosed\": [1,2,3}", new SimpleReadOptions(false, 100, false, false, false, false));
            parser.readValue(null);
            fail("Expected JsonIoException");
        } catch (JsonIoException e) {
            String msg = e.getMessage();
            assertTrue(msg.contains("line:"));
            assertTrue(msg.contains("col:"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testInvalidEscapeSequenceThrows() {
        try {
            JsonParser parser = parserFor("\"bad\\x\"", new SimpleReadOptions(false, 100, false, false, false, false));
            parser.readValue(null);
            fail("Expected JsonIoException for invalid escape");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Invalid character escape"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }
}
