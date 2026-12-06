package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser.ParserNumberCache;
import com.cedarsoftware.io.JsonParser.ParserStringCache;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

import static org.junit.Assert.*;

public class JsonParserTest {

    /* ----------------------------------------------------------------------
     * Helper classes – minimal concrete implementations required to
     * instantiate JsonParser.  They implement only the methods that are
     * exercised by the tests.
     * ---------------------------------------------------------------------- */

    /** Minimal FastReader implementation sufficient for the parser tests. */
    private static class StubFastReader extends FastReader {
        private final Reader reader;
        private final Deque<Integer> pushback = new ArrayDeque<>();
        private int line = 1;
        private int col = 0;
        private final StringBuilder snippet = new StringBuilder();

        public StubFastReader(String content) {
            this.reader = new StringReader(content);
        }

        @Override
        public int read() throws IOException {
            int c;
            if (!pushback.isEmpty()) {
                c = pushback.pop();
            } else {
                c = reader.read();
            }
            if (c == '\n') {
                line++;
                col = 0;
            } else {
                col++;
            }
            if (c != -1) {
                snippet.append((char) c);
                if (snippet.length() > 100) {
                    snippet.delete(0, snippet.length() - 100);
                }
            }
            return c;
        }

        @Override
        public void pushback(char c) {
            pushback.push((int) c);
        }

        @Override
        public int getLine() {
            return line;
        }

        @Override
        public int getCol() {
            return col;
        }

        @Override
        public String getLastSnippet() {
            return snippet.toString();
        }
    }

    /** Minimal ReadOptions implementation – returns defaults suitable for tests. */
    private static class StubReadOptions implements ReadOptions {
        @Override public boolean isFloatingPointDouble() { return true; }
        @Override public boolean isFloatingPointBigDecimal() { return false; }
        @Override public boolean isFloatingPointBoth() { return false; }
        @Override public boolean isIntegerTypeLong() { return true; }
        @Override public boolean isIntegerTypeBigInteger() { return false; }
        @Override public boolean isIntegerTypeBoth() { return false; }
        @Override public boolean isAllowNanAndInfinity() { return true; }
        @Override public ClassLoader getClassLoader() { return getClass().getClassLoader(); }
        @Override public boolean isFailOnUnknownType() { return false; }
        @Override public Class<?> getUnknownTypeClass() { return null; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getMaxDepth() { return 100; }
        @Override public int getLruSize() { return 64; }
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
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** Minimal ReferenceTracker implementation – stores references in a map. */
    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) { return map.get(id); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Minimal Resolver implementation – only the abstract methods required for the tests. */
    private static class StubResolver extends Resolver {
        private final ReadOptions readOptions;
        private final ReferenceTracker references;
        private final Converter converter; // can be null for our tests

        public StubResolver(ReadOptions readOptions, ReferenceTracker references) {
            super(readOptions, references, null);
            this.readOptions = readOptions;
            this.references = references;
            this.converter = null;
        }

        @Override public ReadOptions getReadOptions() { return readOptions; }
        @Override public ReferenceTracker getReferences() { return references; }
        @Override public Converter getConverter() { return converter; }
        @Override public <T> T toJavaObjects(JsonObject rootObj, Type rootType) { return null; }
        @Override public <T> T traverseJsonObject(JsonObject root) { return null; }
        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, Type compType) { return null; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override protected void traverseMap(JsonObject jsonObj) {}
        @Override public boolean valueToTarget(JsonObject jsonObject) { return false; }
        @Override protected void setArrayElement(Object array, int index, Object element) {}
        @Override protected Object resolveArray(Type suggestedType, List<Object> list) {
            // For the purpose of these tests we simply return the list itself.
            return list;
        }
    }

    /** Helper to create a JsonParser instance for a given JSON string. */
    private JsonParser createParser(String json) {
        StubFastReader reader = new StubFastReader(json);
        StubResolver resolver = new StubResolver(new StubReadOptions(), new StubReferenceTracker());
        return new JsonParser(reader, resolver);
    }

    /* ----------------------------------------------------------------------
     * Tests for cacheString – verifies the caching strategy.
     * ---------------------------------------------------------------------- */

    @Test
    public void testCacheStringEmptyAndShortStrings() throws Exception {
        JsonParser parser = createParser("\"\""); // content irrelevant for cacheString

        // Access the private cacheString method via reflection
        Method cacheString = JsonParser.class.getDeclaredMethod("cacheString", String.class);
        cacheString.setAccessible(true);

        // Empty string – should return the canonical empty instance
        String empty = (String) cacheString.invoke(parser, "");
        assertSame("", empty);

        // Length 1 – should be interned
        String a = (String) cacheString.invoke(parser, "a");
        String a2 = (String) cacheString.invoke(parser, "a");
        assertSame(a, a2);
        assertTrue(a == a.intern());

        // Length 2 – also interned
        String ab = (String) cacheString.invoke(parser, "ab");
        String ab2 = (String) cacheString.invoke(parser, "ab");
        assertSame(ab, ab2);
        assertTrue(ab == ab.intern());
    }

    @Test
    public void testCacheStringMediumAndLongStrings() throws Exception {
        JsonParser parser = createParser("\"\"");

        Method cacheString = JsonParser.class.getDeclaredMethod("cacheString", String.class);
        cacheString.setAccessible(true);

        // Length 10 – should be cached in the instance cache
        String ten = "abcdefghij";
        String cachedTen = (String) cacheString.invoke(parser, ten);
        String cachedTen2 = (String) cacheString.invoke(parser, ten);
        assertSame(cachedTen, cachedTen2);

        // Length 40 – exceeds the small‑string threshold, should not be cached
        String longStr = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890abcd";
        String result1 = (String) cacheString.invoke(parser, longStr);
        String result2 = (String) cacheString.invoke(parser, longStr);
        // They may be the same object if the JVM interns, but the parser's logic does not cache it.
        // We assert that they are equal but not necessarily the same reference.
        assertEquals(longStr, result1);
        assertEquals(longStr, result2);
        // Ensure that the instance cache does not contain the long string
        Field stringCacheField = JsonParser.class.getDeclaredField("stringCache");
        stringCacheField.setAccessible(true);
        Map<String, String> stringCache = (Map<String, String>) stringCacheField.get(parser);
        assertFalse(stringCache.containsKey(longStr));
    }

    /* ----------------------------------------------------------------------
     * Tests for readNumber – integer, long, big integer, floating point,
     * NaN/Infinity handling, and caching.
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadNumberSimpleIntegerAndCache() throws Exception {
        JsonParser parser = createParser("123");
        Method readNumber = JsonParser.class.getDeclaredMethod("readNumber", int.class);
        readNumber.setAccessible(true);

        // First call – parse 123
        Number n1 = (Number) readNumber.invoke(parser, (int) '1');
        assertTrue(n1 instanceof Long);
        assertEquals(123L, n1.longValue());

        // Second call – same value should be retrieved from cache
        Number n2 = (Number) readNumber.invoke(parser, (int) '1');
        assertSame(n1, n2);
    }

    @Test
    public void testReadNumberNegativeAndFloat() throws Exception {
        JsonParser parser = createParser("-45.67");
        Method readNumber = JsonParser.class.getDeclaredMethod("readNumber", int.class);
        readNumber.setAccessible(true);

        Number num = (Number) readNumber.invoke(parser, (int) '-');
        assertTrue(num instanceof Double);
        assertEquals(-45.67, num.doubleValue(), 0.000001);
    }

    @Test
    public void testReadNumberBigIntegerFallback() throws Exception {
        // 30 digits – exceeds Long.MAX_VALUE
        String big = "123456789012345678901234567890";
        JsonParser parser = createParser(big);
        Method readNumber = JsonParser.class.getDeclaredMethod("readNumber", int.class);
        readNumber.setAccessible(true);

        Number result = (Number) readNumber.invoke(parser, (int) '1');
        // StubReadOptions does not enable big‑integer mode, so the parser should
        // return a Long that wraps the overflowed value.
        assertTrue(result instanceof Long);
        // The overflowed value is the low 64 bits of the big integer.
        long expected = new BigInteger(big).longValue();
        assertEquals(expected, result.longValue());
    }

    @Test
    public void testReadNumberNaNAndInfinity() throws Exception {
        // NaN
        JsonParser parserNaN = createParser("NaN");
        Method readNumber = JsonParser.class.getDeclaredMethod("readNumber", int.class);
        readNumber.setAccessible(true);
        Number nan = (Number) readNumber.invoke(parserNaN, (int) 'N');
        assertTrue(Double.isNaN(nan.doubleValue()));

        // Positive Infinity
        JsonParser parserInf = createParser("Infinity");
        Number inf = (Number) readNumber.invoke(parserInf, (int) 'I');
        assertTrue(Double.isInfinite(inf.doubleValue()));
        assertTrue(inf.doubleValue() > 0);

        // Negative Infinity
        JsonParser parserNegInf = createParser("-Infinity");
        Number negInf = (Number) readNumber.invoke(parserNegInf, (int) '-');
        assertTrue(Double.isInfinite(negInf.doubleValue()));
        assertTrue(negInf.doubleValue() < 0);
    }

    /* ----------------------------------------------------------------------
     * Tests for readString – simple strings, escaped characters,
     * Unicode escapes, and surrogate pair handling.
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadStringSimple() throws Exception {
        JsonParser parser = createParser("\"hello\"");
        Method readString = JsonParser.class.getDeclaredMethod("readString");
        readString.setAccessible(true);

        // The leading quote is consumed by readString itself, so we position the reader
        // just after the opening quote.
        String result = (String) readString.invoke(parser);
        assertEquals("hello", result);
    }

    @Test
    public void testReadStringEscapedCharacters() throws Exception {
        JsonParser parser = createParser("\"line1\\nline2\\t\\\"quote\\\"\"");
        Method readString = JsonParser.class.getDeclaredMethod("readString");
        readString.setAccessible(true);

        String result = (String) readString.invoke(parser);
        assertEquals("line1\nline2\t\"quote\"", result);
    }

    @Test
    public void testReadStringUnicodeAndSurrogatePairs() throws Exception {
        // Unicode for © (U+00A9) and a surrogate pair for 😀 (U+1F600)
        JsonParser parser = createParser("\"\\u00A9 and \\uD83D\\uDE00\"");
        Method readString = JsonParser.class.getDeclaredMethod("readString");
        readString.setAccessible(true);

        String result = (String) readString.invoke(parser);
        assertEquals("\u00A9 and \uD83D\uDE00", result);
    }

    @Test
    public void testReadStringInvalidUnicodeThrows() throws Exception {
        JsonParser parser = createParser("\"\\u00GZ\"");
        Method readString = JsonParser.class.getDeclaredMethod("readString");
        readString.setAccessible(true);

        try {
            readString.invoke(parser);
            fail("Expected JsonIoException due to invalid Unicode escape");
        } catch (Exception e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            assertTrue(cause instanceof JsonIoException);
            assertTrue(cause.getMessage().contains("Expected hexadecimal digit"));
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for readFieldName and readJsonObject – basic object parsing,
     * handling of special @type, @id, and unknown fields.
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadJsonObjectSimple() throws Exception {
        // {"name":"Bob","age":30}
        JsonParser parser = createParser("{\"name\":\"Bob\",\"age\":30}");
        Method readValue = JsonParser.class.getDeclaredMethod("readValue", Type.class);
        readValue.setAccessible(true);

        Object result = readValue.invoke(parser, null);
        assertTrue(result instanceof JsonObject);
        JsonObject obj = (JsonObject) result;
        assertEquals("Bob", obj.get("name"));
        assertEquals(30L, obj.get("age"));
    }

    @Test
    public void testReadJsonObjectWithSpecialFields() throws Exception {
        // {"@type":"java.lang.String","@id":5,"value":"test"}
        JsonParser parser = createParser("{\"@type\":\"java.lang.String\",\"@id\":5,\"value\":\"test\"}");
        Method readValue = JsonParser.class.getDeclaredMethod("readValue", Type.class);
        readValue.setAccessible(true);

        JsonObject obj = (JsonObject) readValue.invoke(parser, null);
        // Verify that @type was resolved
        assertEquals("java.lang.String", obj.getTypeString());
        assertEquals(String.class, obj.getType());

        // Verify @id handling – the reference tracker should contain the object
        Field referencesField = JsonParser.class.getDeclaredField("references");
        referencesField.setAccessible(true);
        ReferenceTracker tracker = (ReferenceTracker) referencesField.get(parser);
        JsonObject stored = tracker.get(5L);
        assertSame(obj, stored);
    }

    /* ----------------------------------------------------------------------
     * Tests for internal caches – ParserStringCache and ParserNumberCache.
     * ---------------------------------------------------------------------- */

    @Test
    public void testParserStringCacheDelegatesToStaticAndInstance() throws Exception {
        // Access the static cache directly to verify it contains a common string
        Field staticCacheField = JsonParser.class.getDeclaredField("STATIC_STRING_CACHE");
        staticCacheField.setAccessible(true);
        Map<String, String> staticCache = (Map<String, String>) staticCacheField.get(null);
        assertTrue(staticCache.containsKey("true"));

        // Create a parser to get its instance cache wrapper
        JsonParser parser = createParser("\"\"");
        Field stringCacheField = JsonParser.class.getDeclaredField("stringCache");
        stringCacheField.setAccessible(true);
        ParserStringCache wrapper = (ParserStringCache) stringCacheField.get(parser);

        // Request a string that is not in the static cache
        String custom = "customKey";
        assertNull(wrapper.get(custom));

        // Put it into the instance cache and retrieve again
        wrapper.put(custom, custom);
        assertEquals(custom, wrapper.get(custom));
    }

    @Test
    public void testParserNumberCacheDelegatesCorrectly() throws Exception {
        // Access static number cache
        Field staticNumCacheField = JsonParser.class.getDeclaredField("STATIC_NUMBER_CACHE");
        staticNumCacheField.setAccessible(true);
        Map<Number, Number> staticNumCache = (Map<Number, Number>) staticNumCacheField.get(null);
        assertTrue(staticNumCache.containsKey(0L));

        JsonParser parser = createParser("0");
        Field numberCacheField = JsonParser.class.getDeclaredField("numberCache");
        numberCacheField.setAccessible(true);
        ParserNumberCache wrapper = (ParserNumberCache) numberCacheField.get(parser);

        // Number not in static cache
        Number customNum = 42L;
        assertNull(wrapper.get(customNum));
        wrapper.put(customNum, customNum);
        assertEquals(customNum, wrapper.get(customNum));
    }

    /* ----------------------------------------------------------------------
     * Test for error handling – unknown token leads to JsonIoException.
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadValueUnknownTokenThrows() throws Exception {
        JsonParser parser = createParser("@");
        Method readValue = JsonParser.class.getDeclaredMethod("readValue", Type.class);
        readValue.setAccessible(true);
        try {
            readValue.invoke(parser, null);
            fail("Expected JsonIoException for unknown token");
        } catch (Exception e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            assertTrue(cause instanceof JsonIoException);
            assertTrue(cause.getMessage().contains("Unknown JSON value type"));
        }
    }
}
