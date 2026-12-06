package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.FastReader;
import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

import static org.junit.Assert.*;

public class JsonParserTest {

    /* ----------------------------------------------------------------------
     * Helper stub implementations required to instantiate JsonParser.
     * ---------------------------------------------------------------------- */

    /** Minimal ReadOptions implementation – only the methods used by JsonParser are implemented. */
    private static class StubReadOptions implements ReadOptions {
        private final boolean allowNanAndInfinity;
        private final int maxDepth;
        private final Map<String, String> typeAlias = new HashMap<>();

        StubReadOptions(boolean allowNanAndInfinity, int maxDepth) {
            this.allowNanAndInfinity = allowNanAndInfinity;
            this.maxDepth = maxDepth;
        }

        void addAlias(String original, String alias) {
            typeAlias.put(original, alias);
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
        @Override public int getLruSize() { return 0; }
        @Override public String getTypeNameAlias(String typeName) { return typeAlias.get(typeName); }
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

    /** Minimal ReferenceTracker implementation – simply stores id → JsonObject mappings. */
    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(JsonObject jObj) { return null; }
        @Override public JsonObject get(Long l) { return map.get(l); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Minimal Resolver – only getReadOptions() and getReferences() are needed for JsonParser. */
    private static class StubResolver extends Resolver {
        StubResolver(ReadOptions ro, ReferenceTracker rt) {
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

    /** Utility to invoke private methods via reflection. */
    private static Object invokePrivate(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /** Creates a JsonParser ready for the supplied JSON text. */
    private JsonParser parserFor(String json, StubReadOptions ro) throws IOException {
        FastReader fr = new FastReader(new StringReader(json));
        StubResolver resolver = new StubResolver(ro, new StubReferenceTracker());
        return new JsonParser(fr, resolver);
    }

    /* ----------------------------------------------------------------------
     * Tests for readString()
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadString_simpleAndEscapes() throws Exception {
        JsonParser parser = parserFor("\"Hello\\nWorld\\t!\"", new StubReadOptions(false, 10));
        // readValue will invoke readString internally
        Object result = parser.readValue(null);
        assertEquals("Hello\nWorld\t!", result);
    }

    @Test
    public void testReadString_unicodeEscape() throws Exception {
        JsonParser parser = parserFor("\"Unicode:\\u263A\"", new StubReadOptions(false, 10));
        Object result = parser.readValue(null);
        assertEquals("Unicode:\u263A", result);
    }

    @Test(expected = JsonIoException.class)
    public void testReadString_unterminatedThrows() throws Exception {
        JsonParser parser = parserFor("\"Missing end", new StubReadOptions(false, 10));
        parser.readValue(null); // should throw because EOF before closing quote
    }

    /* ----------------------------------------------------------------------
     * Tests for readNumber() – integer, long, big integer, double, NaN/Infinity
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadNumber_integerCaching() throws Exception {
        JsonParser parser = parserFor("123", new StubReadOptions(false, 10));
        Number n = (Number) parser.readValue(null);
        assertTrue(n instanceof Long);
        assertEquals(123L, n.longValue());

        // second read of same number should return cached instance (==)
        parser = parserFor("123", new StubReadOptions(false, 10));
        Number n2 = (Number) parser.readValue(null);
        assertSame(n, n2);
    }

    @Test
    public void testReadNumber_bigIntegerBeyondLong() throws Exception {
        // 25 digit number – exceeds Long.MAX_VALUE
        String big = "1234567890123456789012345";
        JsonParser parser = parserFor(big, new StubReadOptions(false, 10));
        Number n = (Number) parser.readValue(null);
        assertTrue(n instanceof Long); // because default is integerTypeLong
        // value wraps around – just ensure it's not the same as parsing to Long directly
        assertNotEquals(new BigInteger(big).longValue(), n.longValue());
    }

    @Test
    public void testReadNumber_floatingPoint() throws Exception {
        JsonParser parser = parserFor("3.14159", new StubReadOptions(false, 10));
        Number n = (Number) parser.readValue(null);
        assertTrue(n instanceof Double);
        assertEquals(3.14159, n.doubleValue(), 0.000001);
    }

    @Test
    public void testReadNumber_nanAndInfinityAllowed() throws Exception {
        StubReadOptions ro = new StubReadOptions(true, 10);
        JsonParser parser = parserFor("NaN", ro);
        Number n = (Number) parser.readValue(null);
        assertTrue(Double.isNaN(n.doubleValue()));

        parser = parserFor("Infinity", ro);
        n = (Number) parser.readValue(null);
        assertTrue(Double.isInfinite(n.doubleValue()));
        assertEquals(Double.POSITIVE_INFINITY, n.doubleValue(), 0);

        parser = parserFor("-Infinity", ro);
        n = (Number) parser.readValue(null);
        assertEquals(Double.NEGATIVE_INFINITY, n.doubleValue(), 0);
    }

    @Test(expected = JsonIoException.class)
    public void testReadNumber_invalidThrows() throws Exception {
        JsonParser parser = parserFor("12a34", new StubReadOptions(false, 10));
        parser.readValue(null);
    }

    /* ----------------------------------------------------------------------
     * Tests for readToken()
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadToken_true() throws Exception {
        JsonParser parser = parserFor("true", new StubReadOptions(false, 10));
        // readValue will hit the token path automatically
        Object result = parser.readValue(null);
        assertEquals(Boolean.TRUE, result);
    }

    @Test(expected = JsonIoException.class)
    public void testReadToken_mismatchThrows() throws Exception {
        JsonParser parser = parserFor("truX", new StubReadOptions(false, 10));
        // Force direct call to private readToken via reflection
        invokePrivate(parser, "readToken", new Class[]{String.class}, "true");
    }

    /* ----------------------------------------------------------------------
     * Tests for readArray()
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadArray_simple() throws Exception {
        JsonParser parser = parserFor("[1,2,3]", new StubReadOptions(false, 10));
        Object arr = parser.readValue(null);
        assertTrue(arr instanceof Object[]);
        Object[] oa = (Object[]) arr;
        assertArrayEquals(new Object[]{1L, 2L, 3L}, oa);
    }

    @Test
    public void testReadArray_withSuggestedComponentType() throws Exception {
        // Use a dummy class for suggested type
        class Dummy {}
        JsonParser parser = parserFor("[\"a\",\"b\"]", new StubReadOptions(false, 10));
        // Use reflection to call readArray with Dummy.class as suggested component type
        Object jsonArray = invokePrivate(parser, "readArray",
                new Class[]{Class.class}, Dummy.class);
        assertTrue(jsonArray instanceof JsonObject);
        JsonObject jo = (JsonObject) jsonArray;
        assertNotNull(jo.getJsonArray());
        assertEquals(2, jo.getJsonArray().length);
    }

    /* ----------------------------------------------------------------------
     * Tests for readJsonObject() – handling of @type, @id, @ref and normal fields
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadJsonObject_withTypeAndId() throws Exception {
        String json = "{\"@type\":\"java.lang.String\",\"@id\":5,\"value\":\"test\"}";
        JsonParser parser = parserFor(json, new StubReadOptions(false, 10));
        JsonObject jo = (JsonObject) parser.readValue(null);
        assertEquals(String.class, jo.getJavaType());
        assertEquals(5L, jo.getId());
        assertEquals("test", jo.get("value"));
    }

    @Test
    public void testReadJsonObject_withRef() throws Exception {
        // First object with @id
        String json = "{\"@id\":10,\"name\":\"first\"}{\"@ref\":10}";
        JsonParser parser = parserFor(json, new StubReadOptions(false, 10));
        JsonObject first = (JsonObject) parser.readValue(null);
        JsonObject second = (JsonObject) parser.readValue(null);
        // second should be a reference object
        assertEquals(10L, second.getReferenceId().longValue());
        assertTrue(second.isFinished());
        // reference tracker should contain the first object
        StubReferenceTracker rt = (StubReferenceTracker) ((StubResolver) parser.getClass()
                .getDeclaredField("references").get(parser)).getReferences();
        assertSame(first, rt.get(10L));
    }

    @Test(expected = JsonIoException.class)
    public void testReadJsonObject_missingColonThrows() throws Exception {
        String json = "{\"key\" \"value\"}";
        JsonParser parser = parserFor(json, new StubReadOptions(false, 10));
        parser.readValue(null);
    }

    /* ----------------------------------------------------------------------
     * Tests for readFieldName()
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadFieldName_valid() throws Exception {
        JsonParser parser = parserFor("\"field\":123", new StubReadOptions(false, 10));
        // Skip whitespace to position before field name
        invokePrivate(parser, "skipWhitespaceRead", new Class[]{boolean.class}, false);
        String field = (String) invokePrivate(parser, "readFieldName", new Class[]{});
        assertEquals("field", field);
    }

    @Test(expected = JsonIoException.class)
    public void testReadFieldName_noQuotesThrows() throws Exception {
        JsonParser parser = parserFor("field:123", new StubReadOptions(false, 10));
        invokePrivate(parser, "readFieldName", new Class[]{});
    }

    /* ----------------------------------------------------------------------
     * Tests for skipWhitespaceRead()
     * ---------------------------------------------------------------------- */

    @Test
    public void testSkipWhitespaceRead_consumesWhitespace() throws Exception {
        JsonParser parser = parserFor("   \n\t  true", new StubReadOptions(false, 10));
        int c = (int) invokePrivate(parser, "skipWhitespaceRead", new Class[]{boolean.class}, true);
        assertEquals('t', c);
    }

    @Test(expected = JsonIoException.class)
    public void testSkipWhitespaceRead_eofWhenThrowOnEof() throws Exception {
        JsonParser parser = parserFor("", new StubReadOptions(false, 10));
        invokePrivate(parser, "skipWhitespaceRead", new Class[]{boolean.class}, true);
    }

    /* ----------------------------------------------------------------------
     * Tests for loadId() and loadRef()
     * ---------------------------------------------------------------------- */

    @Test
    public void testLoadId_storesInReferenceTracker() throws Exception {
        StubReadOptions ro = new StubReadOptions(false, 10);
        JsonParser parser = parserFor("", ro);
        JsonObject jo = new JsonObject();
        invokePrivate(parser, "loadId", new Class[]{Object.class, JsonObject.class}, 42L, jo);
        assertEquals(42L, jo.getId());
        StubReferenceTracker rt = (StubReferenceTracker) ((StubResolver) parser.getClass()
                .getDeclaredField("references").get(parser)).getReferences();
        assertSame(jo, rt.get(42L));
    }

    @Test(expected = JsonIoException.class)
    public void testLoadId_nonLongThrows() throws Exception {
        JsonParser parser = parserFor("", new StubReadOptions(false, 10));
        JsonObject jo = new JsonObject();
        invokePrivate(parser, "loadId", new Class[]{Object.class, JsonObject.class}, "not-a-number", jo);
    }

    @Test
    public void testLoadRef_marksReferenceAndFinished() throws Exception {
        JsonParser parser = parserFor("", new StubReadOptions(false, 10));
        JsonObject jo = new JsonObject();
        invokePrivate(parser, "loadRef", new Class[]{Object.class, JsonValue.class}, 77L, jo);
        assertEquals(77L, jo.getReferenceId().longValue());
        assertTrue(jo.isFinished());
    }

    @Test(expected = JsonIoException.class)
    public void testLoadRef_nonLongThrows() throws Exception {
        JsonParser parser = parserFor("", new StubReadOptions(false, 10));
        JsonObject jo = new JsonObject();
        invokePrivate(parser, "loadRef", new Class[]{Object.class, JsonValue.class}, "bad", jo);
    }

    /* ----------------------------------------------------------------------
     * Tests for loadType()
     * ---------------------------------------------------------------------- */

    @Test
    public void testLoadType_resolvesClass() throws Exception {
        JsonParser parser = parserFor("", new StubReadOptions(false, 10));
        Class<?> clazz = (Class<?>) invokePrivate(parser, "loadType", new Class[]{Object.class}, "java.lang.Integer");
        assertEquals(Integer.class, clazz);
    }

    @Test
    public void testLoadType_withAlias() throws Exception {
        StubReadOptions ro = new StubReadOptions(false, 10);
        ro.addAlias("my.Int", "java.lang.Integer");
        JsonParser parser = parserFor("", ro);
        Class<?> clazz = (Class<?>) invokePrivate(parser, "loadType", new Class[]{Object.class}, "my.Int");
        assertEquals(Integer.class, clazz);
    }

    @Test(expected = JsonIoException.class)
    public void testLoadType_nonStringThrows() throws Exception {
        JsonParser parser = parserFor("", new StubReadOptions(false, 10));
        invokePrivate(parser, "loadType", new Class[]{Object.class}, 123);
    }

    /* ----------------------------------------------------------------------
     * Tests for error() and getMessage()
     * ---------------------------------------------------------------------- */

    @Test
    public void testError_includesLineColSnippet() {
        // Build a parser with malformed JSON to trigger an error
        JsonParser parser = null;
        try {
            parser = parserFor("{\"a\":", new StubReadOptions(false, 10));
            parser.readValue(null);
            fail("Expected exception");
        } catch (JsonIoException e) {
            String msg = e.getMessage();
            assertThat(msg, Matchers.containsString("line:"));
            assertThat(msg, Matchers.containsString("col:"));
            assertThat(msg, Matchers.containsString("EOF reached"));
        } catch (IOException ioe) {
            fail("Unexpected IOException");
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for readValue() – overall dispatch logic
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadValue_stringAtRoot() throws Exception {
        JsonParser parser = parserFor("\"root\"", new StubReadOptions(false, 10));
        Object val = parser.readValue(null);
        assertEquals("root", val);
    }

    @Test
    public void testReadValue_booleanTrue() throws Exception {
        JsonParser parser = parserFor("true", new StubReadOptions(false, 10));
        Object val = parser.readValue(null);
        assertEquals(Boolean.TRUE, val);
    }

    @Test
    public void testReadValue_null() throws Exception {
        JsonParser parser = parserFor("null", new StubReadOptions(false, 10));
        Object val = parser.readValue(null);
        assertNull(val);
    }

    @Test
    public void testReadValue_emptyArrayReturnsSingleton() throws Exception {
        JsonParser parser = parserFor("[]", new StubReadOptions(false, 10));
        Object val = parser.readValue(null);
        // The parser returns the shared EMPTY_ARRAY instance for an empty array token
        Field emptyArrayField = JsonParser.class.getDeclaredField("EMPTY_ARRAY");
        emptyArrayField.setAccessible(true);
        JsonObject emptySingleton = (JsonObject) emptyArrayField.get(null);
        assertSame(emptySingleton, val);
    }

    @Test(expected = JsonIoException.class)
    public void testReadValue_unknownTokenThrows() throws Exception {
        JsonParser parser = parserFor("@", new StubReadOptions(false, 10));
        parser.readValue(null);
    }

    /* ----------------------------------------------------------------------
     * Test for maximum parse depth enforcement
     * ---------------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void testReadValue_exceedsMaxDepth() throws Exception {
        // Build a deeply nested array beyond maxDepth = 2
        String json = "[[[]]]";
        JsonParser parser = parserFor(json, new StubReadOptions(false, 2));
        parser.readValue(null);
    }
}
