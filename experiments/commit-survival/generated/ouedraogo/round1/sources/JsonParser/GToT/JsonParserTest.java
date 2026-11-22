package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.FastReader;
import org.junit.Test;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

import static org.junit.Assert.*;

public class JsonParserTest {

    /* ----------------------------------------------------------------------
     *  Helper stub implementations required to construct a JsonParser
     * ---------------------------------------------------------------------- */

    /** Minimal {@link ReadOptions} implementation – all flags are false/neutral. */
    private static class StubReadOptions implements ReadOptions {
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
        @Override public int getLruSize() { return 2500; }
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

    /** Minimal {@link ReferenceTracker} – stores id → JsonObject mapping. */
    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(JsonObject jObj) { return null; }
        @Override public JsonObject get(Long jObj) { return map.get(jObj); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Minimal concrete {@link Resolver}. All abstract methods are no‑ops for the parser. */
    private static class StubResolver extends Resolver {
        private final StubReadOptions readOptions = new StubReadOptions();
        private final StubReferenceTracker references = new StubReferenceTracker();

        protected StubResolver() {
            super(new StubReadOptions(), new StubReferenceTracker(), null);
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
        @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return o; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {}
        @Override protected void cleanup() {}
        @Override protected void traverseMap(JsonObject jsonObj) {}
        @Override public boolean valueToTarget(JsonObject jsonObject) { return false; }
        @Override public boolean isConvertable(Class<?> type) { return false; }
    }

    /** Helper to create a JsonParser for a given JSON string. */
    private JsonParser parserFor(String json) throws IOException {
        Reader r = new StringReader(json);
        FastReader fastReader = new FastReader(r);
        return new JsonParser(fastReader, new StubResolver());
    }

    /** Helper to invoke private methods via reflection. */
    private Object invoke(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /* ----------------------------------------------------------------------
     *  1. readValue – basic JSON types
     * ---------------------------------------------------------------------- */
    @Test
    public void testReadValue_String() throws Exception {
        JsonParser p = parserFor("\"hello\"");
        Object result = p.readValue(null);
        assertEquals("hello", result);
    }

    @Test
    public void testReadValue_Number() throws Exception {
        JsonParser p = parserFor("12345");
        Object result = p.readValue(null);
        assertEquals(12345L, result);
    }

    @Test
    public void testReadValue_BooleanTrue() throws Exception {
        JsonParser p = parserFor("true");
        Object result = p.readValue(null);
        assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testReadValue_BooleanFalse() throws Exception {
        JsonParser p = parserFor("false");
        Object result = p.readValue(null);
        assertEquals(Boolean.FALSE, result);
    }

    @Test
    public void testReadValue_Null() throws Exception {
        JsonParser p = parserFor("null");
        Object result = p.readValue(null);
        assertNull(result);
    }

    @Test
    public void testReadValue_EmptyArray() throws Exception {
        JsonParser p = parserFor("[]");
        Object result = p.readValue(null);
        // The parser returns the singleton EMPTY_ARRAY for a lone empty array token.
        assertSame(JsonParser.class.getDeclaredField("EMPTY_ARRAY").get(null), result);
    }

    @Test
    public void testReadValue_Object() throws Exception {
        JsonParser p = parserFor("{\"a\":1,\"b\":true}");
        Object result = p.readValue(null);
        assertTrue(result instanceof JsonObject);
        JsonObject jo = (JsonObject) result;
        assertEquals(1L, jo.get("a"));
        assertEquals(Boolean.TRUE, jo.get("b"));
    }

    @Test
    public void testReadValue_ArrayOfInts() throws Exception {
        JsonParser p = parserFor("[1,2,3]");
        Object result = p.readValue(null);
        assertTrue(result instanceof Object[]);
        Object[] arr = (Object[]) result;
        assertArrayEquals(new Object[]{1L, 2L, 3L}, arr);
    }

    @Test(expected = JsonIoException.class)
    public void testReadValue_UnknownToken() throws Exception {
        JsonParser p = parserFor("@");
        p.readValue(null);
    }

    /* ----------------------------------------------------------------------
     *  2. readNumber – integer, floating point, NaN/Infinity handling
     * ---------------------------------------------------------------------- */
    @Test
    public void testReadNumber_Integer() throws Exception {
        JsonParser p = parserFor("9876");
        Number n = (Number) invoke(p, "readNumber", new Class[]{int.class}, '9');
        assertEquals(Long.class, n.getClass());
        assertEquals(9876L, n.longValue());
    }

    @Test
    public void testReadNumber_FloatingPoint() throws Exception {
        JsonParser p = parserFor("3.1415");
        Number n = (Number) invoke(p, "readNumber", new Class[]{int.class}, '3');
        assertTrue(n instanceof Double);
        assertEquals(3.1415, n.doubleValue(), 0.000001);
    }

    @Test
    public void testReadNumber_NaN_Allowed() throws Exception {
        // Build a parser with allowNanAndInfinity = true
        StubReadOptions opts = new StubReadOptions() {
            @Override public boolean isAllowNanAndInfinity() { return true; }
        };
        StubResolver resolver = new StubResolver() {
            @Override public ReadOptions getReadOptions() { return opts; }
        };
        JsonParser p = new JsonParser(new FastReader(new StringReader("NaN")), resolver);
        Number n = (Number) invoke(p, "readNumber", new Class[]{int.class}, 'N');
        assertTrue(Double.isNaN(n.doubleValue()));
    }

    @Test
    public void testReadNumber_Infinity_Allowed() throws Exception {
        StubReadOptions opts = new StubReadOptions() {
            @Override public boolean isAllowNanAndInfinity() { return true; }
        };
        StubResolver resolver = new StubResolver() {
            @Override public ReadOptions getReadOptions() { return opts; }
        };
        JsonParser p = new JsonParser(new FastReader(new StringReader("-Infinity")), resolver);
        Number n = (Number) invoke(p, "readNumber", new Class[]{int.class}, '-');
        assertEquals(Double.NEGATIVE_INFINITY, n.doubleValue(), 0);
    }

    @Test(expected = JsonIoException.class)
    public void testReadNumber_InvalidNumber() throws Exception {
        JsonParser p = parserFor("123abc");
        invoke(p, "readNumber", new Class[]{int.class}, '1');
    }

    /* ----------------------------------------------------------------------
     *  3. readString – escapes, unicode, error handling
     * ---------------------------------------------------------------------- */
    @Test
    public void testReadString_Simple() throws Exception {
        JsonParser p = parserFor("\"simple\"");
        // Skip the opening quote manually because readString expects it already consumed
        p.input.read(); // consume first quote
        String s = (String) invoke(p, "readString", new Class[]{});
        assertEquals("simple", s);
    }

    @Test
    public void testReadString_Escapes() throws Exception {
        JsonParser p = parserFor("\"line\\nbreak\\tTabbed\\\\Slash\\\"Quote\"");
        p.input.read(); // consume opening quote
        String s = (String) invoke(p, "readString", new Class[]{});
        assertEquals("line\nbreak\tTabbed\\Slash\"Quote", s);
    }

    @Test
    public void testReadString_UnicodeEscape() throws Exception {
        JsonParser p = parserFor("\"unicode:\\u00A9\"");
        p.input.read(); // opening quote
        String s = (String) invoke(p, "readString", new Class[]{});
        assertEquals("unicode:©", s);
    }

    @Test(expected = JsonIoException.class)
    public void testReadString_Unterminated() throws Exception {
        JsonParser p = parserFor("\"unterminated");
        p.input.read(); // opening quote
        invoke(p, "readString", new Class[]{});
    }

    @Test(expected = JsonIoException.class)
    public void testReadString_InvalidEscape() throws Exception {
        JsonParser p = parserFor("\"bad\\x\"");
        p.input.read(); // opening quote
        invoke(p, "readString", new Class[]{});
    }

    /* ----------------------------------------------------------------------
     *  4. loadId and loadRef – proper type checking and reference storage
     * ---------------------------------------------------------------------- */
    @Test
    public void testLoadId_Valid() throws Exception {
        JsonParser p = parserFor("{\"@id\":5}");
        JsonObject obj = new JsonObject();
        invoke(p, "loadId", new Class[]{Object.class, JsonObject.class}, 5L, obj);
        assertEquals(5L, obj.getId());
        assertSame(obj, ((StubReferenceTracker) p.references).get(5L));
    }

    @Test(expected = JsonIoException.class)
    public void testLoadId_InvalidType() throws Exception {
        JsonParser p = parserFor("{\"@id\":\"notNumber\"}");
        JsonObject obj = new JsonObject();
        invoke(p, "loadId", new Class[]{Object.class, JsonObject.class}, "notNumber", obj);
    }

    @Test
    public void testLoadRef_Valid() throws Exception {
        JsonParser p = parserFor("{\"@ref\":10}");
        JsonObject obj = new JsonObject();
        invoke(p, "loadRef", new Class[]{Object.class, JsonValue.class}, 10L, obj);
        assertEquals(Long.valueOf(10L), obj.getReferenceId());
        assertTrue(obj.isFinished());
    }

    @Test(expected = JsonIoException.class)
    public void testLoadRef_InvalidType() throws Exception {
        JsonParser p = parserFor("{\"@ref\":\"bad\"}");
        JsonObject obj = new JsonObject();
        invoke(p, "loadRef", new Class[]{Object.class, JsonValue.class}, "bad", obj);
    }

    /* ----------------------------------------------------------------------
     *  5. loadType – class resolution, alias handling, unknown type fallback
     * ---------------------------------------------------------------------- */
    @Test
    public void testLoadType_KnownClass() throws Exception {
        JsonParser p = parserFor("{\"@type\":\"java.util.ArrayList\"}");
        Class<?> clazz = (Class<?>) invoke(p, "loadType", new Class[]{Object.class}, "java.util.ArrayList");
        assertEquals(ArrayList.class, clazz);
    }

    @Test
    public void testLoadType_Alias() throws Exception {
        // StubReadOptions returns an alias for "MyList" -> "java.util.LinkedList"
        StubReadOptions opts = new StubReadOptions() {
            @Override public String getTypeNameAlias(String typeName) {
                return "java.util.LinkedList".equals(typeName) ? null : "java.util.LinkedList";
            }
        };
        StubResolver resolver = new StubResolver() {
            @Override public ReadOptions getReadOptions() { return opts; }
        };
        JsonParser p = new JsonParser(new FastReader(new StringReader("\"dummy\"")), resolver);
        Class<?> clazz = (Class<?>) invoke(p, "loadType", new Class[]{Object.class}, "MyList");
        assertEquals(LinkedList.class, clazz);
    }

    @Test
    public void testLoadType_UnknownType_Fallback() throws Exception {
        StubReadOptions opts = new StubReadOptions() {
            @Override public boolean isFailOnUnknownType() { return false; }
            @Override public Class<?> getUnknownTypeClass() { return HashMap.class; }
        };
        StubResolver resolver = new StubResolver() {
            @Override public ReadOptions getReadOptions() { return opts; }
        };
        JsonParser p = new JsonParser(new FastReader(new StringReader("\"dummy\"")), resolver);
        Class<?> clazz = (Class<?>) invoke(p, "loadType", new Class[]{Object.class}, "com.nonexistent.Foo");
        assertEquals(HashMap.class, clazz);
    }

    @Test(expected = JsonIoException.class)
    public void testLoadType_UnknownAndFail() throws Exception {
        StubReadOptions opts = new StubReadOptions() {
            @Override public boolean isFailOnUnknownType() { return true; }
        };
        StubResolver resolver = new StubResolver() {
            @Override public ReadOptions getReadOptions() { return opts; }
        };
        JsonParser p = new JsonParser(new FastReader(new StringReader("\"dummy\"")), resolver);
        invoke(p, "loadType", new Class[]{Object.class}, "com.unknown.Type");
    }

    /* ----------------------------------------------------------------------
     *  6. readToken – success and failure paths
     * ---------------------------------------------------------------------- */
    @Test
    public void testReadToken_True() throws Exception {
        JsonParser p = parserFor("true");
        // The first character 't' is already consumed by readValue; we call readToken for the rest.
        invoke(p, "readToken", new Class[]{String.class}, "true");
        // No exception means success.
    }

    @Test(expected = JsonIoException.class)
    public void testReadToken_Mismatch() throws Exception {
        JsonParser p = parserFor("truX");
        invoke(p, "readToken", new Class[]{String.class}, "true");
    }

    /* ----------------------------------------------------------------------
     *  7. skipWhitespaceRead – whitespace handling and EOF detection
     * ---------------------------------------------------------------------- */
    @Test
    public void testSkipWhitespaceRead_Spaces() throws Exception {
        JsonParser p = parserFor("   \n\t 42");
        int c = (int) invoke(p, "skipWhitespaceRead", new Class[]{boolean.class}, true);
        assertEquals('4', c);
    }

    @Test(expected = JsonIoException.class)
    public void testSkipWhitespaceRead_EOF_Throws() throws Exception {
        JsonParser p = parserFor("   "); // only whitespace, then EOF
        invoke(p, "skipWhitespaceRead", new Class[]{boolean.class}, true);
    }

    /* ----------------------------------------------------------------------
     *  8. readArray – suggested component type handling
     * ---------------------------------------------------------------------- */
    @Test
    public void testReadArray_SuggestedComponent() throws Exception {
        JsonParser p = parserFor("[1,2,3]");
        // Suggest component type Integer (wrapper) – parser will wrap result in JsonObject
        Object result = invoke(p, "readArray", new Class[]{Class.class}, Integer.class);
        assertTrue(result instanceof JsonObject);
        JsonObject jsonArray = (JsonObject) result;
        assertArrayEquals(new Object[]{1L, 2L, 3L}, jsonArray.getJsonArray());
        assertEquals(Integer[].class, jsonArray.getTarget().getClass());
    }

    @Test
    public void testReadArray_NoSuggestion() throws Exception {
        JsonParser p = parserFor("[\"a\",\"b\"]");
        Object result = invoke(p, "readArray", new Class[]{Class.class}, null);
        assertTrue(result instanceof Object[]);
        Object[] arr = (Object[]) result;
        assertArrayEquals(new Object[]{"a", "b"}, arr);
    }

    /* ----------------------------------------------------------------------
     *  9. readJsonObject – handling of @type, @id, @ref and regular fields
     * ---------------------------------------------------------------------- */
    @Test
    public void testReadJsonObject_WithSpecialFields() throws Exception {
        String json = "{\"@type\":\"java.util.ArrayList\",\"@id\":7,\"name\":\"test\"}";
        JsonParser p = parserFor(json);
        JsonObject obj = (JsonObject) invoke(p, "readJsonObject", new Class[]{Class.class}, null);
        assertEquals(ArrayList.class, obj.getJavaType());
        assertEquals(7L, obj.getId());
        assertEquals("test", obj.get("name"));
    }

    @Test
    public void testReadJsonObject_EmptyObject() throws Exception {
        JsonParser p = parserFor("{}");
        JsonObject obj = (JsonObject) invoke(p, "readJsonObject", new Class[]{Class.class}, null);
        assertTrue(obj.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * 10. error & getMessage – exception contains line/col info
     * ---------------------------------------------------------------------- */
    @Test
    public void testError_IncludesLocation() throws Exception {
        JsonParser p = parserFor("{\"a\":}");
        try {
            // Force an error by trying to read a field name after the colon where no value exists.
            invoke(p, "readJsonObject", new Class[]{Class.class}, null);
            fail("Expected JsonIoException");
        } catch (JsonIoException ex) {
            String msg = ex.getMessage();
            assertTrue(msg.contains("line:"));
            assertTrue(msg.contains("col:"));
        }
    }

    /* ----------------------------------------------------------------------
     * 11. parse depth limit – exceeding max depth triggers error
     * ---------------------------------------------------------------------- */
    @Test(expected = JsonIoException.class)
    public void testMaxDepthExceeded() throws Exception {
        // Build options with maxDepth = 1 (very shallow)
        StubReadOptions opts = new StubReadOptions() {
            @Override public int getMaxDepth() { return 1; }
        };
        StubResolver resolver = new StubResolver() {
            @Override public ReadOptions getReadOptions() { return opts; }
        };
        // Deeply nested object: {"a":{"b":{"c":1}}}
        JsonParser p = new JsonParser(new FastReader(new StringReader("{\"a\":{\"b\":{\"c\":1}}}")), resolver);
        p.readValue(null); // should fail when parsing inner object
    }

    /* ----------------------------------------------------------------------
     * 12. readInteger & readFloatingPoint – big number handling
     * ---------------------------------------------------------------------- */
    @Test
    public void testReadInteger_BigIntegerWhenOptionEnabled() throws Exception {
        StubReadOptions opts = new StubReadOptions() {
            @Override public boolean isIntegerTypeBigInteger() { return true; }
        };
        StubResolver resolver = new StubResolver() {
            @Override public ReadOptions getReadOptions() { return opts; }
        };
        JsonParser p = new JsonParser(new FastReader(new StringReader("12345678901234567890")), resolver);
        Number n = (Number) invoke(p, "readNumber", new Class[]{int.class}, '1');
        assertTrue(n instanceof BigInteger);
        assertEquals(new BigInteger("12345678901234567890"), n);
    }

    @Test
    public void testReadFloatingPoint_BigDecimalWhenOptionEnabled() throws Exception {
        StubReadOptions opts = new StubReadOptions() {
            @Override public boolean isFloatingPointBigDecimal() { return true; }
        };
        StubResolver resolver = new StubResolver() {
            @Override public ReadOptions getReadOptions() { return opts; }
        };
        JsonParser p = new JsonParser(new FastReader(new StringReader("1.2345678901234567890")), resolver);
        Number n = (Number) invoke(p, "readNumber", new Class[]{int.class}, '1');
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal("1.2345678901234567890"), n);
    }

    /* ----------------------------------------------------------------------
     * 13. readFieldName – proper error when missing quotes or colon
     * ---------------------------------------------------------------------- */
    @Test(expected = JsonIoException.class)
    public void testReadFieldName_MissingQuotes() throws Exception {
        JsonParser p = parserFor("{unquoted:1}");
        // Position the reader after the opening brace
        p.input.read(); // consume '{'
        invoke(p, "readFieldName", new Class[]{});
    }

    @Test(expected = JsonIoException.class)
    public void testReadFieldName_MissingColon() throws Exception {
        JsonParser p = parserFor("{\"key\" 1}");
        p.input.read(); // consume '{'
        invoke(p, "readFieldName", new Class[]{});
    }
}
