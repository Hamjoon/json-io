package com.cedarsoftware.io;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.JsonParser.ParserNumberCache;
import com.cedarsoftware.io.JsonParser.ParserStringCache;
import com.cedarsoftware.util.FastReader;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

import static org.junit.Assert.*;

public class JsonParserTest {

    private JsonParser parser;
    private FastReader fastReader;

    /**
     * Minimal stub implementations of the library interfaces that are required only for the
     * parts of {@link JsonParser} exercised by the tests.  They return simple, deterministic
     * values and never throw.
     */
    private static class StubReadOptions implements ReadOptions {
        @Override public boolean isFloatingPointDouble() { return true; }
        @Override public boolean isFloatingPointBigDecimal() { return false; }
        @Override public boolean isFloatingPointBoth() { return false; }
        @Override public boolean isIntegerTypeLong() { return true; }
        @Override public boolean isIntegerTypeBigInteger() { return false; }
        @Override public boolean isIntegerTypeBoth() { return false; }
        @Override public boolean isAllowNanAndInfinity() { return true; }
        @Override public ClassLoader getClassLoader() { return Thread.currentThread().getContextClassLoader(); }
        @Override public boolean isFailOnUnknownType() { return false; }
        @Override public Class<?> getUnknownTypeClass() { return null; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getMaxDepth() { return 100; }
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

    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();
        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) { return map.get(id); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    private static class StubResolver extends Resolver {
        private final StubReadOptions opts = new StubReadOptions();
        private final StubReferenceTracker refs = new StubReferenceTracker();

        StubResolver() { super(new StubReadOptions(), new StubReferenceTracker(), null); }

        @Override public ReadOptions getReadOptions() { return opts; }
        @Override public ReferenceTracker getReferences() { return refs; }
        @Override public Converter getConverter() { return null; }
        @Override public <T> T toJavaObjects(JsonObject rootObj, java.lang.reflect.Type rootType) { return null; }
        @Override public <T> T traverseJsonObject(JsonObject root) { return null; }
        @Override protected void traverseSpecificType(JsonObject jsonObj) {}
        @Override protected void traverseObject(JsonObject jsonObj) {}
        @Override public SealedSupplier getSealedSupplier() { return null; }
        @Override public void push(JsonObject jsonObject) {}
        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) { return null; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override protected void cleanup() {}
        @Override protected void traverseMap(JsonObject jsonObj) {}
        @Override public boolean valueToTarget(JsonObject jsonObject) { return false; }
        @Override protected void setArrayElement(Object array, int index, Object element) {}
        @Override protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) { return list; }
    }

    @Before
    public void setUp() throws Exception {
        fastReader = new FastReader(new StringReader(""));
        parser = new JsonParser(fastReader, new StubResolver());
    }

    /** Helper to invoke private methods via reflection. */
    private Object invokePrivate(String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = JsonParser.class.getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(parser, args);
    }

    @Test
    public void testReadStringSimple() throws Exception {
        fastReader = new FastReader(new StringReader("\"hello world\""));
        parser = new JsonParser(fastReader, new StubResolver());

        // readString expects the opening quote already consumed, so we manually consume it
        fastReader.read(); // consume first quote
        String result = (String) invokePrivate("readString", new Class<?>[0]);
        assertEquals("hello world", result);
    }

    @Test
    public void testReadStringEscapedUnicodeAndSurrogatePair() throws Exception {
        // The string contains:
        // - a simple escaped quote (\")
        // - a Unicode escape for the snowman (U+2603)
        // - a surrogate pair representing the musical G clef (U+1D11E)
        String json = "\"\\\"\\u2603\\uD834\\uDD1E\"";
        fastReader = new FastReader(new StringReader(json));
        parser = new JsonParser(fastReader, new StubResolver());

        fastReader.read(); // consume opening quote
        String result = (String) invokePrivate("readString", new Class<?>[0]);

        assertEquals("\"☃𝄞", result);
    }

    @Test
    public void testCacheStringBehaviour() throws Exception {
        // Empty string (fast path)
        String empty = (String) invokePrivate("cacheString", new Class<?>[]{String.class}, "");
        assertSame("", empty);

        // Very short string (interned)
        String shortStr = (String) invokePrivate("cacheString", new Class<?>[]{String.class}, "ab");
        assertSame(shortStr.intern(), shortStr);

        // Medium string should be cached in the instance cache
        String medium = "mediumLengthString";
        String cachedFirst = (String) invokePrivate("cacheString", new Class<?>[]{String.class}, medium);
        String cachedSecond = (String) invokePrivate("cacheString", new Class<?>[]{String.class}, new String(medium));
        assertSame(cachedFirst, cachedSecond);
    }

    @Test
    public void testReadIntegerAndBigInteger() throws Exception {
        // Normal long
        Number n1 = (Number) invokePrivate("readInteger", new Class<?>[]{String.class}, "12345");
        assertTrue(n1 instanceof Long);
        assertEquals(12345L, n1.longValue());

        // Force BigInteger path by using a StubReadOptions that enables big integer
        StubReadOptions opts = new StubReadOptions() {
            @Override public boolean isIntegerTypeBigInteger() { return true; }
        };
        StubResolver resolver = new StubResolver() {
            @Override public ReadOptions getReadOptions() { return opts; }
        };
        parser = new JsonParser(fastReader, resolver);
        Number n2 = (Number) invokePrivate("readInteger", new Class<?>[]{String.class}, "12345678901234567890");
        assertTrue(n2 instanceof BigInteger);
        assertEquals(new BigInteger("12345678901234567890"), n2);
    }

    @Test
    public void testReadFloatingPointAndBigDecimal() throws Exception {
        // Normal double
        Number d1 = (Number) invokePrivate("readFloatingPoint", new Class<?>[]{String.class}, "3.14159");
        assertTrue(d1 instanceof Double);
        assertEquals(3.14159, d1.doubleValue(), 0.000001);

        // Force BigDecimal path
        StubReadOptions opts = new StubReadOptions() {
            @Override public boolean isFloatingPointBigDecimal() { return true; }
        };
        StubResolver resolver = new StubResolver() {
            @Override public ReadOptions getReadOptions() { return opts; }
        };
        parser = new JsonParser(fastReader, resolver);
        Number d2 = (Number) invokePrivate("readFloatingPoint", new Class<?>[]{String.class}, "2.71828");
        assertTrue(d2 instanceof BigDecimal);
        assertEquals(new BigDecimal("2.71828"), d2);
    }

    @Test
    public void testReadNumberSimpleInteger() throws Exception {
        fastReader = new FastReader(new StringReader("42"));
        parser = new JsonParser(fastReader, new StubResolver());

        Number n = (Number) invokePrivate("readNumber", new Class<?>[]{int.class}, fastReader.read());
        assertTrue(n instanceof Long);
        assertEquals(42L, n.longValue());
    }

    @Test
    public void testReadNumberFloatAndScientific() throws Exception {
        fastReader = new FastReader(new StringReader("-12.34e2"));
        parser = new JsonParser(fastReader, new StubResolver());

        Number n = (Number) invokePrivate("readNumber", new Class<?>[]{int.class}, fastReader.read());
        assertTrue(n instanceof Double);
        assertEquals(-1234.0, n.doubleValue(), 0.0001);
    }

    @Test
    public void testReadNumberNaNAndInfinity() throws Exception {
        fastReader = new FastReader(new StringReader("NaN"));
        parser = new JsonParser(fastReader, new StubResolver());

        Number n = (Number) invokePrivate("readNumber", new Class<?>[]{int.class}, fastReader.read());
        assertTrue(Double.isNaN(n.doubleValue()));

        fastReader = new FastReader(new StringReader("-Infinity"));
        parser = new JsonParser(fastReader, new StubResolver());
        Number n2 = (Number) invokePrivate("readNumber", new Class<?>[]{int.class}, fastReader.read());
        assertTrue(Double.isInfinite(n2.doubleValue()));
        assertTrue(n2.doubleValue() < 0);
    }

    @Test
    public void testReadTokenValidAndInvalid() throws Exception {
        fastReader = new FastReader(new StringReader("true"));
        parser = new JsonParser(fastReader, new StubResolver());

        // token "true" should succeed
        invokePrivate("readToken", new Class<?>[]{String.class}, "true");

        // token "false" with mismatched input should throw JsonIoException
        fastReader = new FastReader(new StringReader("truX"));
        parser = new JsonParser(fastReader, new StubResolver());
        try {
            invokePrivate("readToken", new Class<?>[]{String.class}, "true");
            fail("Expected JsonIoException");
        } catch (Exception e) {
            assertTrue(e.getCause() instanceof JsonIoException || e instanceof JsonIoException);
        }
    }

    @Test
    public void testSkipWhitespaceRead() throws Exception {
        fastReader = new FastReader(new StringReader("   \n\t  5"));
        parser = new JsonParser(fastReader, new StubResolver());

        int c = (int) invokePrivate("skipWhitespaceRead", new Class<?>[]{boolean.class}, true);
        assertEquals('5', c);
    }

    @Test
    public void testReadArraySimple() throws Exception {
        // JSON array [1,2,3]
        fastReader = new FastReader(new StringReader("[1,2,3]"));
        parser = new JsonParser(fastReader, new StubResolver());

        // readArray expects that '[' has already been consumed by readValue,
        // so we let readValue do the work.
        Object result = parser.readValue(Object.class);
        assertTrue(result instanceof List);
        List<?> list = (List<?>) result;
        assertEquals(Arrays.asList(1L, 2L, 3L), list);
    }

    @Test
    public void testReadJsonObjectWithIdAndRef() throws Exception {
        // {"@id":1,"name":"Alice","friend":{"@ref":1}}
        String json = "{\"@id\":1,\"name\":\"Alice\",\"friend\":{\"@ref\":1}}";
        fastReader = new FastReader(new StringReader(json));
        parser = new JsonParser(fastReader, new StubResolver());

        Object result = parser.readValue(Object.class);
        assertTrue(result instanceof JsonObject);
        JsonObject root = (JsonObject) result;

        // Verify @id handling
        assertEquals(1L, root.getId());

        // Verify normal field
        assertEquals("Alice", root.get("name"));

        // Verify that the nested object has a reference id set
        JsonObject nested = (JsonObject) root.get("friend");
        assertTrue(nested.isReference());
        assertEquals(Long.valueOf(1L), nested.getReferenceId());
    }

    @Test
    public void testLoadEnumCreatesEmptyItemsWhenMissing() throws Exception {
        // {"@enum":"java.time.DayOfWeek"}
        String json = "{\"@enum\":\"java.time.DayOfWeek\"}";
        fastReader = new FastReader(new StringReader(json));
        parser = new JsonParser(fastReader, new StubResolver());

        JsonObject obj = (JsonObject) parser.readValue(Object.class);
        assertEquals(java.time.DayOfWeek.class, obj.getType());

        // Since no @items were supplied, JsonObject should hold an empty items array
        assertArrayEquals(new Object[0], obj.getItems());
    }

    @Test
    public void testLoadItemsAndKeysValidation() throws Exception {
        // {"@items":[1,2,3],"@keys":["a","b","c"]}
        String json = "{\"@items\":[1,2,3],\"@keys\":[\"a\",\"b\",\"c\"]}";
        fastReader = new FastReader(new StringReader(json));
        parser = new JsonParser(fastReader, new StubResolver());

        JsonObject obj = (JsonObject) parser.readValue(Object.class);
        assertArrayEquals(new Object[]{1L, 2L, 3L}, obj.getItems());
        assertArrayEquals(new Object[]{"a", "b", "c"}, obj.getKeys());
    }

    @Test
    public void testErrorWhenUnexpectedCharacterInReadValue() throws Exception {
        fastReader = new FastReader(new StringReader("@"));
        parser = new JsonParser(fastReader, new StubResolver());

        try {
            parser.readValue(Object.class);
            fail("Expected JsonIoException due to unknown JSON value");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Unknown JSON value type"));
        }
    }
}
