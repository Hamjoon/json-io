package com.cedarsoftware.io;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.JsonParser.ParserNumberCache;
import com.cedarsoftware.io.JsonParser.ParserStringCache;
import com.cedarsoftware.util.FastReader;
import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.Type;
import java.math.BigInteger;
import java.util.*;

import static org.junit.Assert.*;

public class JsonParserTest {

    /** -----------------------------------------------------------------
     *  Helper classes to provide the minimal infrastructure required by
     *  JsonParser.  They implement the library interfaces without any
     *  external dependencies and keep the tests focused on the parser logic.
     *  ----------------------------------------------------------------- */
    private static class SimpleReadOptions implements ReadOptions {
        private final boolean allowNanAndInfinity;
        private final boolean integerBigInteger;
        private final boolean floatingBigDecimal;
        private final int maxDepth;

        SimpleReadOptions(boolean allowNanAndInfinity,
                          boolean integerBigInteger,
                          boolean floatingBigDecimal,
                          int maxDepth) {
            this.allowNanAndInfinity = allowNanAndInfinity;
            this.integerBigInteger = integerBigInteger;
            this.floatingBigDecimal = floatingBigDecimal;
            this.maxDepth = maxDepth;
        }

        @Override public boolean isFloatingPointDouble() { return !floatingBigDecimal; }
        @Override public boolean isFloatingPointBigDecimal() { return floatingBigDecimal; }
        @Override public boolean isFloatingPointBoth() { return false; }
        @Override public boolean isIntegerTypeLong() { return !integerBigInteger; }
        @Override public boolean isIntegerTypeBigInteger() { return integerBigInteger; }
        @Override public boolean isIntegerTypeBoth() { return false; }
        @Override public boolean isAllowNanAndInfinity() { return allowNanAndInfinity; }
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

    /** Minimal concrete Resolver – only resolveArray is used by the tests. */
    private static class SimpleResolver extends Resolver {
        SimpleResolver(ReadOptions ro, ReferenceTracker rt) {
            super(ro, rt, null);
        }

        @Override public <T> T toJavaObjects(JsonObject rootObj, Type rootType) { return null; }
        @Override public <T> T traverseJsonObject(JsonObject root) { return null; }
        @Override protected void traverseSpecificType(JsonObject jsonObj) {}
        @Override protected void traverseObject(JsonObject jsonObj) {}
        @Override public SealedSupplier getSealedSupplier() { return null; }
        @Override public void push(JsonObject jsonObject) {}
        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, Type compType) { return null; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override protected void traverseMap(JsonObject jsonObj) {}
        @Override public boolean valueToTarget(JsonObject jsonObject) { return false; }
        @Override protected void setArrayElement(Object array, int index, Object element) {}
        @Override protected Object resolveArray(Type suggestedType, List<Object> list) {
            // For the purpose of the tests we simply return the list itself.
            return list;
        }
    }

    /** -----------------------------------------------------------------
     *  Factory method that builds a JsonParser ready for a given JSON string.
     *  ----------------------------------------------------------------- */
    private JsonParser parserFor(String json, ReadOptions options) throws IOException {
        FastReader reader = new FastReader(new StringReader(json));
        SimpleReferenceTracker tracker = new SimpleReferenceTracker();
        SimpleResolver resolver = new SimpleResolver(options, tracker);
        return new JsonParser(reader, resolver);
    }

    /** -----------------------------------------------------------------
     *  1. Simple string parsing
     *  ----------------------------------------------------------------- */
    @Test
    public void testReadSimpleString() throws Exception {
        JsonParser parser = parserFor("\"hello world\"", new SimpleReadOptions(false, false, false, 100));
        Object result = parser.readValue(null);
        assertTrue(result instanceof String);
        assertEquals("hello world", result);
    }

    /** -----------------------------------------------------------------
     *  2. Escape sequences inside a string
     *  ----------------------------------------------------------------- */
    @Test
    public void testReadEscapedString() throws Exception {
        JsonParser parser = parserFor("\"line\\nbreak\\tend\"", new SimpleReadOptions(false, false, false, 100));
        String result = (String) parser.readValue(null);
        assertEquals("line\nbreak\tend", result);
    }

    /** -----------------------------------------------------------------
     *  3. Unicode escape
     *  ----------------------------------------------------------------- */
    @Test
    public void testReadUnicodeEscape() throws Exception {
        JsonParser parser = parserFor("\"\\u0041\\u0062\\u0063\"", new SimpleReadOptions(false, false, false, 100));
        String result = (String) parser.readValue(null);
        assertEquals("Abc", result);
    }

    /** -----------------------------------------------------------------
     *  4. Surrogate‑pair (emoji) handling
     *  ----------------------------------------------------------------- */
    @Test
    public void testReadSurrogatePair() throws Exception {
        // 😀 = U+1F600 => "\uD83D\uDE00"
        JsonParser parser = parserFor("\"\\uD83D\\uDE00\"", new SimpleReadOptions(false, false, false, 100));
        String result = (String) parser.readValue(null);
        String expected = new String(Character.toChars(0x1F600));
        assertEquals(expected, result);
    }

    /** -----------------------------------------------------------------
     *  5. Integer numbers
     *  ----------------------------------------------------------------- */
    @Test
    public void testReadIntegerNumber() throws Exception {
        JsonParser parser = parserFor("12345", new SimpleReadOptions(false, false, false, 100));
        Number n = (Number) parser.readValue(null);
        assertTrue(n instanceof Long);
        assertEquals(12345L, n.longValue());
    }

    @Test
    public void testReadNegativeInteger() throws Exception {
        JsonParser parser = parserFor("-987", new SimpleReadOptions(false, false, false, 100));
        Number n = (Number) parser.readValue(null);
        assertTrue(n instanceof Long);
        assertEquals(-987L, n.longValue());
    }

    /** -----------------------------------------------------------------
     *  6. Floating‑point numbers
     *  ----------------------------------------------------------------- */
    @Test
    public void testReadFloatingPoint() throws Exception {
        JsonParser parser = parserFor("3.14159", new SimpleReadOptions(false, false, false, 100));
        Number n = (Number) parser.readValue(null);
        assertTrue(n instanceof Double);
        assertEquals(3.14159, n.doubleValue(), 0.000001);
    }

    /** -----------------------------------------------------------------
     *  7. BigInteger handling when option is enabled
     *  ----------------------------------------------------------------- */
    @Test
    public void testReadBigIntegerWhenEnabled() throws Exception {
        // Number larger than Long.MAX_VALUE
        String big = "123456789012345678901234567890";
        JsonParser parser = parserFor(big, new SimpleReadOptions(false, true, false, 100));
        Number n = (Number) parser.readValue(null);
        assertTrue(n instanceof BigInteger);
        assertEquals(new BigInteger(big), n);
    }

    /** -----------------------------------------------------------------
     *  8. NaN / Infinity when allowed
     *  ----------------------------------------------------------------- */
    @Test
    public void testReadNaNAndInfinityAllowed() throws Exception {
        ReadOptions opts = new SimpleReadOptions(true, false, false, 100);
        JsonParser parserNaN = parserFor("NaN", opts);
        Number nan = (Number) parserNaN.readValue(null);
        assertTrue(Double.isNaN(nan.doubleValue()));

        JsonParser parserInf = parserFor("Infinity", opts);
        Number posInf = (Number) parserInf.readValue(null);
        assertTrue(Double.isInfinite(posInf.doubleValue()));
        assertTrue(posInf.doubleValue() > 0);

        JsonParser parserNegInf = parserFor("-Infinity", opts);
        Number negInf = (Number) parserNegInf.readValue(null);
        assertTrue(Double.isInfinite(negInf.doubleValue()));
        assertTrue(negInf.doubleValue() < 0);
    }

    /** -----------------------------------------------------------------
     *  9. Simple array parsing
     *  ----------------------------------------------------------------- */
    @Test
    public void testReadSimpleArray() throws Exception {
        JsonParser parser = parserFor("[1,2,3]", new SimpleReadOptions(false, false, false, 100));
        @SuppressWarnings("unchecked")
        List<Object> list = (List<Object>) parser.readValue(null);
        assertEquals(3, list.size());
        assertEquals(1L, ((Number) list.get(0)).longValue());
        assertEquals(2L, ((Number) list.get(1)).longValue());
        assertEquals(3L, ((Number) list.get(2)).longValue());
    }

    /** -----------------------------------------------------------------
     *  10. Empty array – should return the shared EMPTY_ARRAY instance
     *  ----------------------------------------------------------------- */
    @Test
    public void testReadEmptyArray() throws Exception {
        JsonParser parser = parserFor("[]", new SimpleReadOptions(false, false, false, 100));
        Object result = parser.readValue(null);
        assertTrue(result instanceof JsonObject);
        JsonObject obj = (JsonObject) result;
        assertEquals(0, obj.size());
    }

    /** -----------------------------------------------------------------
     *  11. Simple object parsing
     *  ----------------------------------------------------------------- */
    @Test
    public void testReadSimpleObject() throws Exception {
        JsonParser parser = parserFor("{\"a\":10,\"b\":true}", new SimpleReadOptions(false, false, false, 100));
        JsonObject obj = (JsonObject) parser.readValue(null);
        assertEquals(2, obj.size());
        assertEquals(10L, ((Number) obj.get("a")).longValue());
        assertEquals(Boolean.TRUE, obj.get("b"));
    }

    /** -----------------------------------------------------------------
     *  12. Empty object
     *  ----------------------------------------------------------------- */
    @Test
    public void testReadEmptyObject() throws Exception {
        JsonParser parser = parserFor("{}", new SimpleReadOptions(false, false, false, 100));
        JsonObject obj = (JsonObject) parser.readValue(null);
        assertEquals(0, obj.size());
    }

    /** -----------------------------------------------------------------
     *  13. Boolean and null literals
     *  ----------------------------------------------------------------- */
    @Test
    public void testReadLiterals() throws Exception {
        JsonParser parserTrue = parserFor("true", new SimpleReadOptions(false, false, false, 100));
        assertEquals(Boolean.TRUE, parserTrue.readValue(null));

        JsonParser parserFalse = parserFor("false", new SimpleReadOptions(false, false, false, 100));
        assertEquals(Boolean.FALSE, parserFalse.readValue(null));

        JsonParser parserNull = parserFor("null", new SimpleReadOptions(false, false, false, 100));
        assertNull(parserNull.readValue(null));
    }

    /** -----------------------------------------------------------------
     *  14. Invalid number format – expect JsonIoException
     *  ----------------------------------------------------------------- */
    @Test(expected = JsonIoException.class)
    public void testInvalidNumberThrows() throws Exception {
        JsonParser parser = parserFor("12a34", new SimpleReadOptions(false, false, false, 100));
        parser.readValue(null);
    }

    /** -----------------------------------------------------------------
     *  15. Unexpected token – expect JsonIoException
     *  ----------------------------------------------------------------- */
    @Test(expected = JsonIoException.class)
    public void testUnexpectedTokenThrows() throws Exception {
        JsonParser parser = parserFor("?", new SimpleReadOptions(false, false, false, 100));
        parser.readValue(null);
    }

    /** -----------------------------------------------------------------
     *  16. Parsing depth limit – exceeding max depth should raise an error
     *  ----------------------------------------------------------------- */
    @Test(expected = JsonIoException.class)
    public void testParseDepthLimitExceeded() throws Exception {
        // maxDepth = 1, but we provide a nested object depth of 2
        ReadOptions opts = new SimpleReadOptions(false, false, false, 1);
        JsonParser parser = parserFor("{\"x\":{\"y\":{}}}", opts);
        parser.readValue(null);
    }

    /** -----------------------------------------------------------------
     *  17. Verify that string caching works for short strings (<=2 chars)
     *  ----------------------------------------------------------------- */
    @Test
    public void testStringCachingForShortStrings() throws Exception {
        JsonParser parser = parserFor("\"ab\"", new SimpleReadOptions(false, false, false, 100));
        String s1 = (String) parser.readValue(null);
        // Re‑parse the same literal – the cached instance should be returned
        parser = parserFor("\"ab\"", new SimpleReadOptions(false, false, false, 100));
        String s2 = (String) parser.readValue(null);
        assertSame(s1, s2);
    }

    /** -----------------------------------------------------------------
     *  18. Verify number caching – repeated integer should return same instance
     *  ----------------------------------------------------------------- */
    @Test
    public void testNumberCaching() throws Exception {
        JsonParser parser = parserFor("42", new SimpleReadOptions(false, false, false, 100));
        Number n1 = (Number) parser.readValue(null);
        parser = parserFor("42", new SimpleReadOptions(false, false, false, 100));
        Number n2 = (Number) parser.readValue(null);
        assertSame(n1, n2);
    }
}
