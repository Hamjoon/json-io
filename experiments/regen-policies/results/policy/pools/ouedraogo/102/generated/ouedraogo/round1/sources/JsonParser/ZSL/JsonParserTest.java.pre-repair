package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.FastReader;
import org.junit.Test;

import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

import static org.junit.Assert.*;

public class JsonParserTest {

    /* -------------------------------------------------------------
     *  Minimal implementations of library interfaces required for
     *  exercising JsonParser.  They intentionally implement only the
     *  methods that the parser calls during the tests.
     *  ------------------------------------------------------------- */
    private static class SimpleReadOptions implements ReadOptions {
        private final boolean allowNanAndInfinity;
        private final int maxDepth;

        SimpleReadOptions(boolean allowNanAndInfinity, int maxDepth) {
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

    private static class SimpleResolver extends Resolver {
        private final ReadOptions readOptions;
        private final ReferenceTracker references;

        SimpleResolver(ReadOptions ro, ReferenceTracker rt) {
            super(ro, rt, null);
            this.readOptions = ro;
            this.references = rt;
        }

        @Override public ReadOptions getReadOptions() { return readOptions; }
        @Override public ReferenceTracker getReferences() { return references; }
        @Override public <T> T toJavaObjects(JsonObject rootObj, Type rootType) { return null; }
        @Override public <T> T traverseJsonObject(JsonObject root) { return null; }
        @Override protected void traverseSpecificType(JsonObject jsonObj) {}
        @Override protected void traverseObject(JsonObject jsonObj) {}
        @Override public SealedSupplier getSealedSupplier() { return null; }
        @Override public void push(JsonObject jsonObject) {}
        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, Type compType) { return o; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override protected void traverseMap(JsonObject jsonObj) {}
        @Override public boolean valueToTarget(JsonObject jsonObject) { return false; }
        @Override protected void setArrayElement(Object array, int index, Object element) {}
        @Override protected Object resolveArray(Type suggestedType, List<Object> list) { return list; }
    }

    private JsonParser createParser(String json) {
        Reader r = new StringReader(json);
        FastReader fr = new FastReader(r);
        SimpleReadOptions ro = new SimpleReadOptions(true, 100);
        SimpleReferenceTracker rt = new SimpleReferenceTracker();
        SimpleResolver resolver = new SimpleResolver(ro, rt);
        return new JsonParser(fr, resolver);
    }

    /* --------------------------  basic literals  -------------------------- */

    @Test
    public void testParseSimpleString() throws Exception {
        JsonParser parser = createParser("\"hello world\"");
        Object v = parser.readValue(Object.class);
        assertEquals("hello world", v);
    }

    @Test
    public void testParseEscapedString() throws Exception {
        JsonParser parser = createParser("\"line\\\\nbreak\\\\t\\\\\\\"quote\\\\u0041\"");
        Object v = parser.readValue(Object.class);
        assertEquals("line\\nbreak\\t\\\"quoteA", v);
    }

    @Test
    public void testParseUnicodeSurrogatePair() throws Exception {
        // Musical G clef U+1D11E -> \uD834\uDD1E
        JsonParser parser = createParser("\"\\\\uD834\\\\uDD1E\"");
        Object v = parser.readValue(Object.class);
        assertEquals(new String(Character.toChars(0x1D11E)), v);
    }

    @Test
    public void testParseTrueFalseNull() throws Exception {
        JsonParser parser = createParser("true");
        assertEquals(Boolean.TRUE, parser.readValue(Object.class));

        parser = createParser("false");
        assertEquals(Boolean.FALSE, parser.readValue(Object.class));

        parser = createParser("null");
        assertNull(parser.readValue(Object.class));
    }

    @Test
    public void testParseIntegerAndCaching() throws Exception {
        JsonParser parser = createParser("[123,123]");
        @SuppressWarnings("unchecked")
        List<Object> list = (List<Object>) parser.readValue(Object.class);
        assertEquals(2, list.size());
        assertTrue(list.get(0) instanceof Long);
        assertTrue(list.get(1) instanceof Long);
        // Second value should be the same cached instance as the first
        assertSame(list.get(0), list.get(1));
    }

    @Test
    public void testParseFloatingPoint() throws Exception {
        JsonParser parser = createParser("12.34");
        Object v = parser.readValue(Object.class);
        assertTrue(v instanceof Double);
        assertEquals(12.34, (Double) v, 0.000001);
    }

    @Test
    public void testParseNaNAndInfinity() throws Exception {
        JsonParser parser = createParser("NaN");
        Object v = parser.readValue(Object.class);
        assertTrue(v instanceof Double);
        assertTrue(Double.isNaN((Double) v));

        parser = createParser("Infinity");
        v = parser.readValue(Object.class);
        assertTrue(Double.isInfinite((Double) v));
        assertTrue(((Double) v) > 0);

        parser = createParser("-Infinity");
        v = parser.readValue(Object.class);
        assertTrue(Double.isInfinite((Double) v));
        assertTrue(((Double) v) < 0);
    }

    @Test
    public void testEmptyArrayHandling() throws Exception {
        JsonParser parser = createParser("[[]]");
        @SuppressWarnings("unchecked")
        List<Object> list = (List<Object>) parser.readValue(Object.class);
        // The inner empty array is represented by the sentinel EMPTY_ARRAY and is omitted.
        assertTrue(list.isEmpty());
    }

    /* --------------------------  object handling  -------------------------- */

    @Test
    public void testParseObjectWithIdAndRef() throws Exception {
        // First object defines @id
        JsonParser parser = createParser("{\"@id\":1,\"name\":\"first\"}");
        JsonObject obj = (JsonObject) parser.readValue(Object.class);
        assertEquals(1L, obj.getId());
        assertEquals("first", obj.get("name"));

        // Second object references the first via @ref
        parser = createParser("{\"@ref\":1}");
        JsonObject refObj = (JsonObject) parser.readValue(Object.class);
        assertEquals(1L, refObj.getReferenceId());
    }

    @Test
    public void testParseObjectWithShortIdSubstitution() throws Exception {
        // "@i" is the short form for "@id"
        JsonParser parser = createParser("{\"@i\":99,\"value\":\"test\"}");
        JsonObject obj = (JsonObject) parser.readValue(Object.class);
        assertEquals(99L, obj.getId());
        assertEquals("test", obj.get("value"));
    }

    @Test
    public void testParseObjectWithType() throws Exception {
        JsonParser parser = createParser("{\"@type\":\"java.util.ArrayList\"}");
        JsonObject obj = (JsonObject) parser.readValue(Object.class);
        assertEquals(ArrayList.class, obj.getType());
    }

    @Test
    public void testParseObjectWithEnum() throws Exception {
        // Define a simple enum inside the test class
        JsonParser parser = createParser("{\"@enum\":\"com.cedarsoftware.io.JsonParserTest$SimpleEnum\"}");
        JsonObject obj = (JsonObject) parser.readValue(Object.class);
        assertEquals(SimpleEnum.class, obj.getType());
        // Items should be set to EMPTY_OBJECT_ARRAY (non‑null)
        assertNotNull(obj.getItems());
        assertEquals(0, obj.getItems().length);
    }

    @Test
    public void testParseObjectWithItemsAndKeys() throws Exception {
        JsonParser parser = createParser("{\"@items\":[1,2,3],\"@keys\":[\"a\",\"b\",\"c\"]}");
        JsonObject obj = (JsonObject) parser.readValue(Object.class);
        assertArrayEquals(new Object[]{1L, 2L, 3L}, obj.getItems());
        assertArrayEquals(new Object[]{"a","b","c"}, obj.getKeys());
    }

    /* --------------------------  internal helper methods  -------------------------- */

    @Test
    public void testCacheStringBehaviour() throws Exception {
        JsonParser parser = createParser("\"ab\"");
        String first = (String) parser.readValue(Object.class);
        // The parser caches short strings (length <=2) via intern()
        assertSame(first.intern(), first);

        // Longer string not in static cache, but should be cached per‑instance
        parser = createParser("\"abcdefgh\"");
        String longStr = (String) parser.readValue(Object.class);
        // second read of the same content using the same parser instance
        parser = new JsonParser(new FastReader(new StringReader("\"abcdefgh\"")), new SimpleResolver(new SimpleReadOptions(true, 10), new SimpleReferenceTracker()));
        String second = (String) parser.readValue(Object.class);
        // As the cache is per‑instance, the two parsers do NOT share the cached instance.
        // However, within the same parser the instance is cached:
        parser = createParser("[\"xyz\",\"xyz\"]");
        @SuppressWarnings("unchecked")
        List<Object> list = (List<Object>) parser.readValue(Object.class);
        assertSame(list.get(0), list.get(1));
    }

    /* --------------------------  auxiliary types  -------------------------- */

    private enum SimpleEnum { A, B, C }
}
