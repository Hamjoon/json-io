package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Before;
import org.junit.Test;

import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.math.BigInteger;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonParserTest {

    /** Simple concrete FastReader that wraps a java.io.Reader.
     *  The real library class provides the same API; this stub is sufficient for the tests. */
    private static class SimpleFastReader extends FastReader {
        private final Reader in;
        private final Deque<Integer> pushback = new ArrayDeque<>();
        private int line = 1, col = 0;

        SimpleFastReader(Reader in) {
            this.in = in;
        }

        @Override
        public int read() throws java.io.IOException {
            int c;
            if (!pushback.isEmpty()) {
                c = pushback.pop();
            } else {
                c = in.read();
            }
            if (c == '\n') {
                line++;
                col = 0;
            } else {
                col++;
            }
            return c;
        }

        @Override
        public void pushback(char c) {
            pushback.push((int) c);
            // adjust column back – not critical for our tests
            col = Math.max(col - 1, 0);
        }

        @Override
        public int getLine() { return line; }

        @Override
        public int getCol() { return col; }

        @Override
        public String getLastSnippet() { return ""; }
    }

    /** Minimal ReadOptions implementation – only the methods used by JsonParser are implemented. */
    private static class SimpleReadOptions implements ReadOptions {
        private final boolean allowNanAndInfinity;
        private final boolean integerBig;
        private final boolean floatingBig;
        private final int maxDepth;

        SimpleReadOptions(boolean allowNanAndInfinity, boolean integerBig, boolean floatingBig, int maxDepth) {
            this.allowNanAndInfinity = allowNanAndInfinity;
            this.integerBig = integerBig;
            this.floatingBig = floatingBig;
            this.maxDepth = maxDepth;
        }

        @Override public boolean isFloatingPointDouble() { return true; }
        @Override public boolean isFloatingPointBigDecimal() { return floatingBig; }
        @Override public boolean isFloatingPointBoth() { return false; }
        @Override public boolean isIntegerTypeLong() { return !integerBig; }
        @Override public boolean isIntegerTypeBigInteger() { return integerBig; }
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
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** Minimal ReferenceTracker implementation – a simple map. */
    private static class SimpleReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) { return map.get(id); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Minimal Resolver implementation – only the bits used by the parser are needed. */
    private static class SimpleResolver extends Resolver {
        private final ReadOptions opts;
        private final ReferenceTracker refs;

        SimpleResolver(ReadOptions opts, ReferenceTracker refs) {
            super(opts, refs, null);
            this.opts = opts;
            this.refs = refs;
        }

        @Override public ReadOptions getReadOptions() { return opts; }
        @Override public ReferenceTracker getReferences() { return refs; }
        @Override public Converter getConverter() { return null; }
        @Override public <T> T toJavaObjects(JsonObject rootObj, Type rootType) { throw new UnsupportedOperationException(); }
        @Override public <T> T traverseJsonObject(JsonObject root) { throw new UnsupportedOperationException(); }
        @Override public void traverseSpecificType(JsonObject jsonObj) {}
        @Override public void traverseObject(JsonObject jsonObj) {}
        @Override public SealedSupplier getSealedSupplier() { return null; }
        @Override public void push(JsonObject jsonObject) {}
        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, Type compType) { return o; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override protected void cleanup() {}
        @Override protected void traverseMap(JsonObject jsonObj) {}
        @Override public boolean valueToTarget(JsonObject jsonObject) { return false; }
        @Override protected void setArrayElement(Object array, int index, Object element) {}
        @Override protected Object resolveArray(Type suggestedType, List<Object> list) {
            // For the purpose of the tests we just return the raw list.
            return list;
        }
    }

    private JsonParser parser;
    private SimpleFastReader fastReader;
    private SimpleResolver resolver;
    private SimpleReadOptions readOptions;
    private SimpleReferenceTracker referenceTracker;

    @Before
    public void setUp() {
        referenceTracker = new SimpleReferenceTracker();
        // default options – no special handling
        readOptions = new SimpleReadOptions(false, false, false, 100);
        resolver = new SimpleResolver(readOptions, referenceTracker);
    }

    /** Helper to create a parser for a given JSON string. */
    private JsonParser createParser(String json) {
        fastReader = new SimpleFastReader(new StringReader(json));
        return new JsonParser(fastReader, resolver);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for readString (including escape handling and surrogate pairs)
     * --------------------------------------------------------------------- */

    @Test
    public void testReadStringSimple() throws Exception {
        parser = createParser("\"hello world\"");
        // readValue will invoke readString internally
        Object result = parser.readValue(null);
        assertEquals("hello world", result);
    }

    @Test
    public void testReadStringWithEscapes() throws Exception {
        parser = createParser("\"Line\\nBreak\\tTab\\u0041\"");
        Object result = parser.readValue(null);
        assertEquals("Line\nBreak\tTabA", result);
    }

    @Test
    public void testReadStringUnicodeSurrogatePair() throws Exception {
        // Musical Symbol G Clef = U+1D11E -> escaped as \uD834\uDD1E
        parser = createParser("\"\\uD834\\uDD1E\"");
        Object result = parser.readValue(null);
        assertEquals("\uD834\uDD1E", result);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for readNumber (integer, floating, big integer, NaN/Infinity)
     * --------------------------------------------------------------------- */

    @Test
    public void testReadNumberInteger() throws Exception {
        parser = createParser("12345");
        Object result = parser.readValue(null);
        assertTrue(result instanceof Long);
        assertEquals(12345L, result);
    }

    @Test
    public void testReadNumberFloatingPoint() throws Exception {
        parser = createParser("12.34");
        Object result = parser.readValue(null);
        assertTrue(result instanceof Double);
        assertEquals(12.34, (Double) result, 0.000001);
    }

    @Test
    public void testReadNumberBigIntegerWhenEnabled() throws Exception {
        // Enable big‑integer mode via ReadOptions
        readOptions = new SimpleReadOptions(false, true, false, 100);
        resolver = new SimpleResolver(readOptions, referenceTracker);
        parser = createParser("123456789012345678901234567890");
        Object result = parser.readValue(null);
        assertTrue(result instanceof BigInteger);
        assertEquals(new BigInteger("123456789012345678901234567890"), result);
    }

    @Test
    public void testReadNumberNaNAndInfinityAllowed() throws Exception {
        readOptions = new SimpleReadOptions(true, false, false, 100);
        resolver = new SimpleResolver(readOptions, referenceTracker);
        // NaN
        parser = createParser("NaN");
        Object nan = parser.readValue(null);
        assertTrue(nan instanceof Double);
        assertTrue(((Double) nan).isNaN());

        // Infinity
        parser = createParser("Infinity");
        Object inf = parser.readValue(null);
        assertEquals(Double.POSITIVE_INFINITY, (Double) inf, 0.0);

        // -Infinity
        parser = createParser("-Infinity");
        Object ninf = parser.readValue(null);
        assertEquals(Double.NEGATIVE_INFINITY, (Double) ninf, 0.0);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for readJsonObject handling of regular fields and special @* keys
     * --------------------------------------------------------------------- */

    @Test
    public void testReadJsonObjectSimpleFields() throws Exception {
        parser = createParser("{\"a\":1,\"b\":true,\"c\":\"text\"}");
        Object obj = parser.readValue(null);
        assertTrue(obj instanceof JsonObject);
        JsonObject jo = (JsonObject) obj;
        assertEquals(1L, jo.get("a"));
        assertEquals(Boolean.TRUE, jo.get("b"));
        assertEquals("text", jo.get("c"));
    }

    @Test
    public void testReadJsonObjectIdAndRefProcessing() throws Exception {
        parser = createParser("{\"@id\":5,\"@ref\":7}");
        JsonObject jo = (JsonObject) parser.readValue(null);
        // @id should have been stored in the reference tracker
        assertEquals(5L, jo.getId());
        assertEquals(jo, referenceTracker.get(5L));

        // @ref should set the reference id on the JsonObject (which is also a JsonValue)
        assertEquals(Long.valueOf(7L), jo.getReferenceId());
    }

    @Test
    public void testReadJsonObjectEnumHandling() throws Exception {
        // Define a simple enum for the test
        enum MyEnum { VALUE1, VALUE2 }

        // The parser will treat the enum value as a string; we only verify that the
        // @enum field causes type setting and that @items are stored.
        parser = createParser("{\"@enum\":\"com.cedarsoftware.io.JsonParserTest$1MyEnum\",\"@items\":[\"VALUE1\",\"VALUE2\"]}");
        JsonObject jo = (JsonObject) parser.readValue(null);
        assertEquals("com.cedarsoftware.io.JsonParserTest$1MyEnum", jo.getTypeString());
        assertArrayEquals(new Object[]{"VALUE1", "VALUE2"}, jo.getItems());
        // The type should resolve to the enum class
        assertEquals(MyEnum.class, jo.getType());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for array parsing
     * --------------------------------------------------------------------- */

    @Test
    public void testReadArraySimple() throws Exception {
        parser = createParser("[1,2,3]");
        Object result = parser.readValue(null);
        assertTrue(result instanceof List);
        List<?> list = (List<?>) result;
        assertEquals(Arrays.asList(1L, 2L, 3L), list);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for error handling – unknown token and malformed JSON
     * --------------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void testReadValueUnknownTokenThrows() throws Exception {
        parser = createParser("?");
        parser.readValue(null);
    }

    @Test(expected = JsonIoException.class)
    public void testReadStringUnterminatedThrows() throws Exception {
        parser = createParser("\"unterminated");
        parser.readValue(null);
    }

    @Test(expected = JsonIoException.class)
    public void testReadNumberMalformedThrows() throws Exception {
        parser = createParser("12.34.56");
        parser.readValue(null);
    }

    /* --------------------------------------------------------------------- *
     *  Direct tests of private utility methods via reflection
     * --------------------------------------------------------------------- */

    @Test
    public void testSkipWhitespaceReadStopsAtFirstNonWhitespace() throws Exception {
        parser = createParser("   \n\t  42");
        // Use reflection to invoke the private method
        Method m = JsonParser.class.getDeclaredMethod("skipWhitespaceRead", boolean.class);
        m.setAccessible(true);
        int c = (int) m.invoke(parser, true);
        assertEquals('4', c);
    }

    @Test
    public void testCacheStringBehaviour() throws Exception {
        parser = createParser("\"ab\"");
        // invoke readString to fill the cache
        String s1 = (String) parser.readValue(null);
        // Now use reflection to call cacheString directly with the same value
        Method cacheMethod = JsonParser.class.getDeclaredMethod("cacheString", String.class);
        cacheMethod.setAccessible(true);
        String s2 = (String) cacheMethod.invoke(parser, s1);
        // For length <=2 the implementation uses String.intern()
        assertSame(s1.intern(), s2);
    }

    /* --------------------------------------------------------------------- *
     *  Helper enum used in enum test – placed inside the test class to keep a
     *  single source file.
     * --------------------------------------------------------------------- */
    public enum DummyEnum { ONE, TWO }
}
