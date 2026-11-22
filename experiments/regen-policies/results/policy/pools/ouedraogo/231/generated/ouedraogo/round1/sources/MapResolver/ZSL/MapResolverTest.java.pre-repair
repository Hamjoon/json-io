package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class MapResolverTest {

    /* ----------------------------------------------------------------------
     * Helper classes – simple concrete implementations of library interfaces
     * ---------------------------------------------------------------------- */

    private static class SimpleReadOptions implements ReadOptions {
        private final Map<String, Injector> injectorMap;

        SimpleReadOptions(Map<String, Injector> injectorMap) {
            this.injectorMap = injectorMap;
        }

        @Override public boolean isFloatingPointDouble() { return false; }
        @Override public boolean isFloatingPointBigDecimal() { return false; }
        @Override public boolean isFloatingPointBoth() { return false; }
        @Override public boolean isIntegerTypeLong() { return false; }
        @Override public boolean isIntegerTypeBigInteger() { return false; }
        @Override public boolean isIntegerTypeBoth() { return false; }
        @Override public boolean isAllowNanAndInfinity() { return false; }
        @Override public ClassLoader getClassLoader() { return getClass().getClassLoader(); }
        @Override public boolean isFailOnUnknownType() { return false; }
        @Override public Class<?> getUnknownTypeClass() { return null; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getMaxDepth() { return 0; }
        @Override public int getLruSize() { return 0; }
        @Override public String getTypeNameAlias(String typeName) { return typeName; }
        @Override public boolean isClassCoerced(Class<?> clazz) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return c; }
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return true; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return injectorMap; }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    private static class SimpleReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) {
            JsonObject o = map.get(id);
            if (o == null) throw new IllegalArgumentException("No reference for id " + id);
            return o;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    private static class SimpleConverter implements Converter {
        @Override public boolean isConversionSupportedFor(Class<?> src, Class<?> dst) {
            if (dst.isAssignableFrom(src)) return true;
            if (Number.class.isAssignableFrom(src) && (dst == Integer.class || dst == Long.class ||
                    dst == Short.class || dst == Byte.class || dst == Double.class ||
                    dst == Float.class)) {
                return true;
            }
            return false;
        }

        @Override public Object convert(Object src, Class<?> dst) {
            if (src == null) return null;
            if (dst.isInstance(src)) return src;
            if (src instanceof Number) {
                Number n = (Number) src;
                if (dst == Integer.class) return n.intValue();
                if (dst == Long.class) return n.longValue();
                if (dst == Short.class) return n.shortValue();
                if (dst == Byte.class) return n.byteValue();
                if (dst == Double.class) return n.doubleValue();
                if (dst == Float.class) return n.floatValue();
            }
            throw new IllegalArgumentException("Unsupported conversion from " + src.getClass() + " to " + dst);
        }

        // Unused overloads – provide simple pass‑through implementations
        @Override public Object convert(JsonObject src, Class<?> dst) { return src; }
    }

    /* ----------------------------------------------------------------------
     * Test harness – a concrete MapResolver that records pushes
     * ---------------------------------------------------------------------- */

    private static class TestMapResolver extends MapResolver {
        final List<JsonObject> pushed = new ArrayList<>();

        TestMapResolver(ReadOptions ro, ReferenceTracker rt, Converter c) {
            super(ro, rt, c);
        }

        @Override public void push(JsonObject jsonObject) {
            pushed.add(jsonObject);
        }

        // The abstract methods that are not exercised directly can stay as no‑ops
        @Override protected Object readWithFactoryIfExists(Object o, Type compType) { return null; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override protected Object resolveArray(Type suggestedType, List<Object> list) { return null; }
    }

    /* ----------------------------------------------------------------------
     * Simple POJOs used in the tests
     * ---------------------------------------------------------------------- */

    public static class SampleBean {
        public Integer num;
        public String text;
        public Object[] arr;
    }

    /* ----------------------------------------------------------------------
     * Tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testTraverseFields_InjectorConversion_LongToInteger() throws Exception {
        // Prepare an injector for the 'num' field (type Integer)
        Field field = SampleBean.class.getDeclaredField("num");
        Injector injector = Injector.create(field, "num");

        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("num", injector);
        SimpleReadOptions readOptions = new SimpleReadOptions(injectorMap);
        SimpleReferenceTracker tracker = new SimpleReferenceTracker();
        SimpleConverter converter = new SimpleConverter();

        TestMapResolver resolver = new TestMapResolver(readOptions, tracker, converter);

        SampleBean bean = new SampleBean();
        JsonObject root = new JsonObject();
        root.setTarget(bean);
        root.put("num", 42L); // Long that should become Integer

        resolver.traverseFields(root);

        Object result = root.get("num");
        assertTrue("Result should be Integer", result instanceof Integer);
        assertEquals(42, ((Integer) result).intValue());
    }

    @Test
    public void testTraverseFields_EmptyStringConvertedToNull() throws Exception {
        // Injector for Integer field
        Field field = SampleBean.class.getDeclaredField("num");
        Injector injector = Injector.create(field, "num");

        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("num", injector);
        SimpleReadOptions readOptions = new SimpleReadOptions(injectorMap);
        SimpleReferenceTracker tracker = new SimpleReferenceTracker();
        SimpleConverter converter = new SimpleConverter();

        TestMapResolver resolver = new TestMapResolver(readOptions, tracker, converter);

        SampleBean bean = new SampleBean();
        JsonObject root = new JsonObject();
        root.setTarget(bean);
        root.put("num", "   "); // empty/blank string

        resolver.traverseFields(root);

        assertNull("Blank string should be converted to null", root.get("num"));
    }

    @Test
    public void testTraverseFields_ArrayValueIsPreservedAndPushed() throws Exception {
        // No injector needed for this test
        SimpleReadOptions readOptions = new SimpleReadOptions(Collections.emptyMap());
        SimpleReferenceTracker tracker = new SimpleReferenceTracker();
        SimpleConverter converter = new SimpleConverter();

        TestMapResolver resolver = new TestMapResolver(readOptions, tracker, converter);

        SampleBean bean = new SampleBean();
        JsonObject root = new JsonObject();
        root.setTarget(bean);

        Object[] array = new Object[] { "alpha", "beta" };
        root.put("arr", array);

        resolver.traverseFields(root);

        // The array should be stored unchanged
        assertSame("Array reference must be unchanged", array, root.get("arr"));

        // A JsonObject representing the array must have been pushed
        assertEquals("One JsonObject should have been pushed", 1, resolver.pushed.size());
        JsonObject pushed = resolver.pushed.get(0);
        assertArrayEquals("Pushed JsonObject must contain the original array items",
                array, pushed.getItems());
    }

    @Test
    public void testTraverseFields_ReferenceResolution() throws Exception {
        // Set up a referenced JsonObject
        JsonObject referenced = new JsonObject();
        referenced.put("value", "referenced value");

        SimpleReferenceTracker tracker = new SimpleReferenceTracker();
        tracker.put(100L, referenced);

        // No injectors required
        SimpleReadOptions readOptions = new SimpleReadOptions(Collections.emptyMap());
        SimpleConverter converter = new SimpleConverter();

        TestMapResolver resolver = new TestMapResolver(readOptions, tracker, converter);

        // Root object that contains a JsonObject with a @ref entry
        JsonObject refHolder = new JsonObject();
        refHolder.put("@ref", 100L); // the library treats the key "@ref" as the reference id

        JsonObject root = new JsonObject();
        root.setTarget(new SampleBean());
        root.put("someField", refHolder);

        resolver.traverseFields(root);

        // After traversal the field should point directly to the referenced object
        Object after = root.get("someField");
        assertSame("Reference should be resolved to the original JsonObject", referenced, after);
    }

    @Test
    public void testTraverseFields_NullValueIsHandled() throws Exception {
        SimpleReadOptions readOptions = new SimpleReadOptions(Collections.emptyMap());
        SimpleReferenceTracker tracker = new SimpleReferenceTracker();
        SimpleConverter converter = new SimpleConverter();

        TestMapResolver resolver = new TestMapResolver(readOptions, tracker, converter);

        JsonObject root = new JsonObject();
        root.setTarget(new SampleBean());
        root.put("text", null);

        resolver.traverseFields(root);

        assertTrue("Null value should remain null after traversal", root.containsKey("text"));
        assertNull("Value associated with 'text' key must be null", root.get("text"));
    }
}
