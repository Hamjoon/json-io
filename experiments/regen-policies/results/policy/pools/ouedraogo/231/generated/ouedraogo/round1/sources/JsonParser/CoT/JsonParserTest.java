package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

import static org.junit.Assert.*;

public class JsonParserTest {

    /* --------------------------------------------------------------
     *  Helper classes – minimal concrete implementations required
     *  to instantiate JsonParser.  They implement only the methods that
     *  are exercised by the parser during the tests.
     * -------------------------------------------------------------- */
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
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return false; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return Collections.emptyMap(); }
        @Override public void clearCaches() {}
        @Override public Map<String, java.lang.reflect.Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    private static class TestReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) { return map.get(id); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    private static class TestResolver extends Resolver {
        private final ReadOptions readOptions;
        private final ReferenceTracker references;

        TestResolver(ReadOptions readOptions, ReferenceTracker references) {
            super(readOptions, references, null);
            this.readOptions = readOptions;
            this.references = references;
        }

        @Override public ReadOptions getReadOptions() { return readOptions; }
        @Override public ReferenceTracker getReferences() { return references; }
        @Override public Converter getConverter() { return null; }

        // The following methods are never exercised by the unit‑tests that focus
        // on the low‑level parsing logic, so simple stub implementations are fine.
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
        @Override protected void cleanup() {}
        @Override protected void traverseMap(JsonObject jsonObj) {}
        @Override public boolean valueToTarget(JsonObject jsonObject) { return false; }
        @Override protected void setArrayElement(Object array, int index, Object element) {}
        @Override protected Object resolveArray(Type suggestedType, List<Object> list) {
            // For the purpose of the tests we simply return the list itself.
            return list;
        }
    }

    private JsonParser parserFor(String json, boolean allowNan, int maxDepth) throws Exception {
        Reader r = new StringReader(json);
        FastReader fastReader = new FastReader(r);          // FastReader has a (Reader) ctor in the library
        TestReadOptions ro = new TestReadOptions(allowNan, maxDepth);
        TestReferenceTracker rt = new TestReferenceTracker();
        TestResolver resolver = new TestResolver(ro, rt);
        return new JsonParser(fastReader, resolver);
    }

    /* --------------------------------------------------------------
     *  1.  Public / package‑private methods of JsonParser
     * -------------------------------------------------------------- */
    // The class itself does not expose any public methods; the only
    // entry point used by callers is readValue(Type).  Because the test
    // class lives in the same package we can invoke it directly.

    /* --------------------------------------------------------------
     *  2.  Basic functionality tests
     * -------------------------------------------------------------- */
    @Test
    public void testReadStringSimple() throws Exception {
        JsonParser parser = parserFor("\"hello world\"", false, 10);
        Object result = parser.readValue(String.class);
        assertEquals("hello world", result);
    }

    @Test
    public void testReadStringWithEscapes() throws Exception {
        JsonParser parser = parserFor("\"line1\\nline2\\t\\\"quoted\\\"\"", false, 10);
        Object result = parser.readValue(String.class);
        assertEquals("line1\nline2\t\"quoted\"", result);
    }

    @Test
    public void testReadStringUnicodeEscape() throws Exception {
        // Unicode for the snowman: \u2603
        JsonParser parser = parserFor("\"snowman:\\u2603\"", false, 10);
        Object result = parser.readValue(String.class);
        assertEquals("snowman:\u2603", result);
    }

    @Test
    public void testReadStringSurrogatePair() throws Exception {
        // Emoji 😀 = U+1F600 => surrogate pair \uD83D\uDE00
        JsonParser parser = parserFor("\"emoji:\\uD83D\\uDE00\"", false, 10);
        Object result = parser.readValue(String.class);
        assertEquals("emoji:\uD83D\uDE00", result);
    }

    @Test
    public void testReadNumberInteger() throws Exception {
        JsonParser parser = parserFor("12345", false, 10);
        Object result = parser.readValue(Long.class);
        assertTrue(result instanceof Long);
        assertEquals(12345L, result);
    }

    @Test
    public void testReadNumberNegativeInteger() throws Exception {
        JsonParser parser = parserFor("-987", false, 10);
        Object result = parser.readValue(Long.class);
        assertEquals(-987L, result);
    }

    @Test
    public void testReadNumberFloatingPoint() throws Exception {
        JsonParser parser = parserFor("3.14159", false, 10);
        Object result = parser.readValue(Double.class);
        assertTrue(result instanceof Double);
        assertEquals(3.14159, (Double) result, 0.000001);
    }

    @Test
    public void testReadNumberScientificNotation() throws Exception {
        JsonParser parser = parserFor("6.022e23", false, 10);
        Object result = parser.readValue(Double.class);
        assertEquals(6.022e23, (Double) result, 1e15);
    }

    @Test
    public void testReadNumberBigIntegerWhenConfigured() throws Exception {
        // Custom ReadOptions that request BigInteger for integers
        TestReadOptions ro = new TestReadOptions(false, 10) {
            @Override public boolean isIntegerTypeBigInteger() { return true; }
        };
        JsonParser parser = new JsonParser(new FastReader(new StringReader("12345678901234567890")), new TestResolver(ro, new TestReferenceTracker()));
        Object result = parser.readValue(BigInteger.class);
        assertTrue(result instanceof BigInteger);
        assertEquals(new BigInteger("12345678901234567890"), result);
    }

    @Test
    public void testReadNumberBigDecimalWhenConfigured() throws Exception {
        TestReadOptions ro = new TestReadOptions(false, 10) {
            @Override public boolean isFloatingPointBigDecimal() { return true; }
        };
        JsonParser parser = new JsonParser(new FastReader(new StringReader("0.12345678901234567890")), new TestResolver(ro, new TestReferenceTracker()));
        Object result = parser.readValue(BigDecimal.class);
        assertTrue(result instanceof BigDecimal);
        assertEquals(new BigDecimal("0.12345678901234567890"), result);
    }

    @Test
    public void testReadNumberNaNAllowed() throws Exception {
        JsonParser parser = parserFor("NaN", true, 10);
        Object result = parser.readValue(Double.class);
        assertTrue(result instanceof Double);
        assertTrue(Double.isNaN((Double) result));
    }

    @Test
    public void testReadNumberInfinityAllowed() throws Exception {
        JsonParser parser = parserFor("-Infinity", true, 10);
        Object result = parser.readValue(Double.class);
        assertTrue(result instanceof Double);
        assertTrue(Double.isInfinite((Double) result));
        assertTrue(((Double) result) < 0);
    }

    @Test
    public void testReadBooleanTrue() throws Exception {
        JsonParser parser = parserFor("true", false, 10);
        Object result = parser.readValue(Boolean.class);
        assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testReadBooleanFalse() throws Exception {
        JsonParser parser = parserFor("false", false, 10);
        Object result = parser.readValue(Boolean.class);
        assertEquals(Boolean.FALSE, result);
    }

    @Test
    public void testReadNull() throws Exception {
        JsonParser parser = parserFor("null", false, 10);
        Object result = parser.readValue(Object.class);
        assertNull(result);
    }

    @Test
    public void testReadEmptyArray() throws Exception {
        JsonParser parser = parserFor("[]", false, 10);
        Object result = parser.readValue(Object.class);
        // The parser returns the shared EMPTY_ARRAY instance for a bare ‘]’
        assertTrue(result instanceof JsonObject);
        assertSame(JsonParser.EMPTY_ARRAY, result);
    }

    @Test
    public void testReadEmptyObject() throws Exception {
        JsonParser parser = parserFor("{}", false, 10);
        Object result = parser.readValue(Object.class);
        assertTrue(result instanceof JsonObject);
        JsonObject jo = (JsonObject) result;
        assertTrue(jo.isEmpty());
    }

    /* --------------------------------------------------------------
     *  3.  Edge‑case & exception tests
     * -------------------------------------------------------------- */
    @Test(expected = JsonIoException.class)
    public void testReadInvalidTokenThrows() throws Exception {
        JsonParser parser = parserFor("truX", false, 10);
        parser.readValue(Boolean.class); // should hit unknown token error
    }

    @Test(expected = JsonIoException.class)
    public void testReadNumberInvalidThrows() throws Exception {
        JsonParser parser = parserFor("12.34.56", false, 10);
        parser.readValue(Double.class);
    }

    @Test(expected = JsonIoException.class)
    public void testReadStringUnterminatedThrows() throws Exception {
        JsonParser parser = parserFor("\"unterminated", false, 10);
        parser.readValue(String.class);
    }

    @Test(expected = JsonIoException.class)
    public void testDepthLimitExceeded() throws Exception {
        // Create a deeply nested structure exceeding the maxDepth of 2
        String json = "{\"a\":{\"b\":{\"c\":1}}}";
        JsonParser parser = parserFor(json, false, 2);
        parser.readValue(Object.class);
    }

    @Test(expected = JsonIoException.class)
    public void testLoadIdWithNonNumber() throws Exception {
        // Force the parser to invoke loadId by feeding an @id with a non‑numeric value.
        String json = "{\"@id\":\"notANumber\"}";
        JsonParser parser = parserFor(json, false, 10);
        parser.readValue(Object.class);
    }

    @Test(expected = JsonIoException.class)
    public void testLoadRefWithNonNumber() throws Exception {
        // Same idea for @ref
        String json = "{\"@ref\":\"oops\"}";
        JsonParser parser = parserFor(json, false, 10);
        parser.readValue(Object.class);
    }

    @Test(expected = JsonIoException.class)
    public void testLoadEnumWithNonString() throws Exception {
        String json = "{\"@enum\":123}";
        JsonParser parser = parserFor(json, false, 10);
        parser.readValue(Object.class);
    }

    @Test(expected = JsonIoException.class)
    public void testLoadItemsWithNonArray() throws Exception {
        String json = "{\"@items\":123}";
        JsonParser parser = parserFor(json, false, 10);
        parser.readValue(Object.class);
    }

    @Test(expected = JsonIoException.class)
    public void testLoadKeysWithNonArray() throws Exception {
        String json = "{\"@keys\":true}";
        JsonParser parser = parserFor(json, false, 10);
        parser.readValue(Object.class);
    }

    /* --------------------------------------------------------------
     *  4.  Cache related verification (indirectly through readValue)
     * -------------------------------------------------------------- */
    @Test
    public void testStringCachingReusesInstance() throws Exception {
        JsonParser parser = parserFor("\"ab\"", false, 10);
        String first = (String) parser.readValue(String.class);
        // Reset parser with the same FastReader to read the same string again
        parser = parserFor("\"ab\"", false, 10);
        String second = (String) parser.readValue(String.class);
        // For strings of length ≤ 2 the parser interns them, so the instances must be identical
        assertSame(first, second);
    }

    @Test
    public void testNumberCachingReusesInstance() throws Exception {
        JsonParser parser = parserFor("42", false, 10);
        Number first = (Number) parser.readValue(Long.class);
        parser = parserFor("42", false, 10);
        Number second = (Number) parser.readValue(Long.class);
        // The static number cache contains the common literals; the same instance should be returned
        assertSame(first, second);
    }
}
