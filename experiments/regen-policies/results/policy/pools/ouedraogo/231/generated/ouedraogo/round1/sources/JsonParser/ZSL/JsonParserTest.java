package com.cedarsoftware.io;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.util.FastReader;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.StringReader;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Unit tests for {@link JsonParser}. The tests use lightweight concrete
 * implementations of {@link ReadOptions}, {@link ReferenceTracker} and
 * {@link Resolver} that are sufficient for exercising the parsing logic.
 */
public class JsonParserTest {

    /* ----------------------------------------------------------------------
     * Simple concrete implementations of the library interfaces
     * ---------------------------------------------------------------------- */

    /** Minimal {@link ReadOptions} implementation used by the tests. */
    private static class SimpleReadOptions implements ReadOptions {
        private final boolean allowNanAndInfinity;
        private final int maxDepth;

        SimpleReadOptions() {
            this(false, 100);
        }

        SimpleReadOptions(boolean allowNanAndInfinity, int maxDepth) {
            this.allowNanAndInfinity = allowNanAndInfinity;
            this.maxDepth = maxDepth;
        }

        @Override public boolean isFloatingPointDouble()                 { return true; }
        @Override public boolean isFloatingPointBigDecimal()            { return false; }
        @Override public boolean isFloatingPointBoth()                 { return false; }
        @Override public boolean isIntegerTypeLong()                    { return true; }
        @Override public boolean isIntegerTypeBigInteger()             { return false; }
        @Override public boolean isIntegerTypeBoth()                    { return false; }
        @Override public boolean isAllowNanAndInfinity()               { return allowNanAndInfinity; }
        @Override public ClassLoader getClassLoader()                  { return Thread.currentThread().getContextClassLoader(); }
        @Override public boolean isFailOnUnknownType()                 { return false; }
        @Override public Class<?> getUnknownTypeClass()                { return null; }
        @Override public boolean isCloseStream()                       { return false; }
        @Override public int getMaxDepth()                             { return maxDepth; }
        @Override public int getLruSize()                              { return 64; }
        @Override public String getTypeNameAlias(String typeName)      { return null; }
        @Override public boolean isClassCoerced(Class<?> clazz)        { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c)           { return null; }
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz){ return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz){ return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz){ return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c){ return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c){ return null; }
        @Override public boolean isReturningJsonObjects()               { return false; }
        @Override public boolean isReturningJavaObjects()              { return false; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse){ return Collections.emptyMap(); }
        @Override public void clearCaches()                           {}
        @Override public Map<String, java.lang.reflect.Field> getDeepDeclaredFields(Class<?> c){ return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions()       { return null; }
        @Override public Object getCustomOption(String key)            { return null; }
    }

    /** Minimal {@link ReferenceTracker} implementation used by the tests. */
    private static class SimpleReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(Long id)             { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id)     { JsonObject o = map.get(id); if (o == null) throw new IllegalArgumentException("Missing id " + id); return o; }
        @Override public void clear()                       { map.clear(); }
        @Override public int size()                          { return map.size(); }
    }

    /** Minimal {@link Resolver} implementation used by the tests. */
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

        @Override protected Object readWithFactoryIfExists(Object o, Type compType) { return o; }

        @Override protected void traverseCollection(JsonObject jsonObj) {}

        @Override protected void traverseArray(JsonObject jsonObj) {}

        @Override protected void cleanup() {}

        @Override protected void traverseMap(JsonObject jsonObj) {}

        @Override public boolean valueToTarget(JsonObject jsonObject) { return false; }

        @Override protected void setArrayElement(Object array, int index, Object element) {}

        @Override public Object resolveArray(Type suggestedType, List<Object> list) {
            // For the purpose of the tests we simply return the raw list.
            return list;
        }
    }

    /** Helper to create a parser for a given JSON string. */
    private JsonParser parserFor(String json) {
        FastReader fr = new FastReader(new StringReader(json));
        SimpleReadOptions ro = new SimpleReadOptions();
        SimpleReferenceTracker rt = new SimpleReferenceTracker();
        SimpleResolver resolver = new SimpleResolver(ro, rt);
        return new JsonParser(fr, resolver);
    }

    /** Helper to create a parser with custom ReadOptions (e.g. allow NaN/Infinity). */
    private JsonParser parserFor(String json, SimpleReadOptions ro) {
        FastReader fr = new FastReader(new StringReader(json));
        SimpleReferenceTracker rt = new SimpleReferenceTracker();
        SimpleResolver resolver = new SimpleResolver(ro, rt);
        return new JsonParser(fr, resolver);
    }

    /* ----------------------------------------------------------------------
     * Tests for primitive JSON values
     * ---------------------------------------------------------------------- */

    @Test
    public void testParseSimpleString() throws Exception {
        JsonParser p = parserFor("\"hello\"");
        Object v = p.readValue(null);
        assertThat(v, instanceOf(String.class));
        assertEquals("hello", v);
    }

    @Test
    public void testStringCachingForShortStrings() throws Exception {
        JsonParser p1 = parserFor("\"ab\"");
        JsonParser p2 = parserFor("\"ab\"");
        String s1 = (String) p1.readValue(null);
        String s2 = (String) p2.readValue(null);
        // Length <=2 strings are interned, therefore identity equality holds.
        assertSame(s1, s2);
    }

    @Test
    public void testParseIntegerNumber() throws Exception {
        JsonParser p = parserFor("123");
        Object v = p.readValue(null);
        assertThat(v, instanceOf(Long.class));
        assertEquals(123L, v);
    }

    @Test
    public void testParseFloatingPointNumber() throws Exception {
        JsonParser p = parserFor("12.34");
        Object v = p.readValue(null);
        assertThat(v, instanceOf(Double.class));
        assertEquals(12.34, (Double) v, 0.000001);
    }

    @Test
    public void testParseBooleanTrue() throws Exception {
        JsonParser p = parserFor("true");
        Object v = p.readValue(null);
        assertEquals(Boolean.TRUE, v);
    }

    @Test
    public void testParseBooleanFalse() throws Exception {
        JsonParser p = parserFor("false");
        Object v = p.readValue(null);
        assertEquals(Boolean.FALSE, v);
    }

    @Test
    public void testParseNull() throws Exception {
        JsonParser p = parserFor("null");
        Object v = p.readValue(null);
        assertNull(v);
    }

    /* ----------------------------------------------------------------------
     * Tests for arrays and objects
     * ---------------------------------------------------------------------- */

    @Test
    public void testParseSimpleArray() throws Exception {
        JsonParser p = parserFor("[1,2,3]");
        Object v = p.readValue(null);
        assertThat(v, instanceOf(List.class));
        List<?> list = (List<?>) v;
        assertEquals(Arrays.asList(1L, 2L, 3L), list);
    }

    @Test
    public void testParseObjectWithIdAndReferenceTracking() throws Exception {
        String json = "{\"@id\":1,\"name\":\"bob\"}";
        SimpleReadOptions ro = new SimpleReadOptions();
        FastReader fr = new FastReader(new StringReader(json));
        SimpleReferenceTracker rt = new SimpleReferenceTracker();
        SimpleResolver resolver = new SimpleResolver(ro, rt);
        JsonParser p = new JsonParser(fr, resolver);

        Object obj = p.readValue(null);
        assertThat(obj, instanceOf(JsonObject.class));
        JsonObject jo = (JsonObject) obj;

        // Verify that the JsonObject contains the field
        assertEquals("bob", jo.get("name"));
        // Verify that the reference tracker holds the object under id 1
        assertSame(jo, rt.get(1L));
        assertEquals(Long.valueOf(1L), jo.getId());
    }

    @Test
    public void testParseObjectWithRef() throws Exception {
        String json = "{\"@ref\":2}";
        SimpleReadOptions ro = new SimpleReadOptions();
        FastReader fr = new FastReader(new StringReader(json));
        SimpleReferenceTracker rt = new SimpleReferenceTracker();
        SimpleResolver resolver = new SimpleResolver(ro, rt);
        JsonParser p = new JsonParser(fr, resolver);

        Object obj = p.readValue(null);
        assertThat(obj, instanceOf(JsonObject.class));
        JsonObject jo = (JsonObject) obj;
        assertEquals(Long.valueOf(2L), jo.getReferenceId());
    }

    /* ----------------------------------------------------------------------
     * Tests for special number literals (NaN, Infinity)
     * ---------------------------------------------------------------------- */

    @Test
    public void testParseNaNWhenAllowed() throws Exception {
        SimpleReadOptions ro = new SimpleReadOptions(true, 100);
        JsonParser p = parserFor("NaN", ro);
        Object v = p.readValue(null);
        assertTrue(v instanceof Double);
        assertTrue(((Double) v).isNaN());
    }

    @Test
    public void testParseInfinityWhenAllowed() throws Exception {
        SimpleReadOptions ro = new SimpleReadOptions(true, 100);
        JsonParser pPos = parserFor("Infinity", ro);
        Object pos = pPos.readValue(null);
        assertEquals(Double.POSITIVE_INFINITY, pos);

        JsonParser pNeg = parserFor("-Infinity", ro);
        Object neg = pNeg.readValue(null);
        assertEquals(Double.NEGATIVE_INFINITY, neg);
    }

    @Test(expected = JsonIoException.class)
    public void testParseNaNWhenNotAllowedThrows() throws Exception {
        JsonParser p = parserFor("NaN");
        p.readValue(null); // should throw
    }

    /* ----------------------------------------------------------------------
     * Tests for parsing depth limits
     * ---------------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void testMaximumParseDepthExceeded() throws Exception {
        // Set max depth to 1, then try to parse a nested object (depth 2)
        SimpleReadOptions ro = new SimpleReadOptions(false, 1);
        String json = "{\"outer\":{\"inner\":5}}";
        JsonParser p = parserFor(json, ro);
        p.readValue(null); // should raise an exception due to depth limit
    }

    /* ----------------------------------------------------------------------
     * Tests for error handling – malformed JSON
     * ---------------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void testErrorOnUnexpectedToken() throws Exception {
        JsonParser p = parserFor("{unquoted:5}");
        p.readValue(null);
    }

    @Test(expected = JsonIoException.class)
    public void testErrorOnInvalidNumber() throws Exception {
        JsonParser p = parserFor("123abc");
        p.readValue(null);
    }

    /* ----------------------------------------------------------------------
     * Tests for internal cache behaviour (string cache larger than 2 chars)
     * ---------------------------------------------------------------------- */

    @Test
    public void testStringCacheForLongerString() throws Exception {
        // The same parser instance parses two identical longer strings via two separate calls.
        // The second call will hit the instance cache.
        String json1 = "\"abcdefgh\"";
        String json2 = "\"abcdefgh\"";
        FastReader fr = new FastReader(new StringReader(json1 + json2));
        SimpleReadOptions ro = new SimpleReadOptions();
        SimpleReferenceTracker rt = new SimpleReferenceTracker();
        SimpleResolver resolver = new SimpleResolver(ro, rt);
        JsonParser parser = new JsonParser(fr, resolver);

        String s1 = (String) parser.readValue(null);
        String s2 = (String) parser.readValue(null);
        // Because the parser caches strings <33 characters, the second instance should be the same reference.
        assertSame(s1, s2);
    }

    /* ----------------------------------------------------------------------
     * Tests for Unicode escape handling inside strings
     * ---------------------------------------------------------------------- */

    @Test
    public void testUnicodeEscapesInString() throws Exception {
        // \"\\u0041\" => "A"
        JsonParser p = parserFor("\"\\u0041\"");
        String result = (String) p.readValue(null);
        assertEquals("A", result);
    }

    @Test
    public void testSurrogatePairEscape() throws Exception {
        // Unicode character U+1F600 (😀) is represented by surrogate pair \uD83D\uDE00
        JsonParser p = parserFor("\"\\uD83D\\uDE00\"");
        String result = (String) p.readValue(null);
        assertEquals("\uD83D\uDE00", result);
        assertEquals(2, result.length()); // two char surrogate pair
    }
}
