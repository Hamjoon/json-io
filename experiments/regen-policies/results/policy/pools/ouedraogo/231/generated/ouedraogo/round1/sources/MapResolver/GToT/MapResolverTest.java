package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.*;
import static org.junit.Assert.*;

public class MapResolverTest {

    /* ----------------------------------------------------------------------
     * Simple stub implementations of library interfaces required for testing.
     * ---------------------------------------------------------------------- */

    /** Minimal ReadOptions implementation – returns default values. */
    private static class StubReadOptions implements ReadOptions {
        private final Map<String, Injector> injectorMap;

        StubReadOptions(Map<String, Injector> injectorMap) {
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
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) {
            return injectorMap != null ? injectorMap : Collections.emptyMap();
        }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** Minimal ReferenceTracker implementation – simple map backed. */
    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) {
            JsonObject o = map.get(id);
            if (o == null) throw new IllegalArgumentException("Reference id not found: " + id);
            return o;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Very small Converter – only handles a few primitive conversions used in tests. */
    private static class StubConverter implements Converter {
        @Override public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
            if (target.isAssignableFrom(source)) return true;
            if (source == String.class && (target == Integer.class || target == int.class)) return true;
            if (source == Long.class && (target == Integer.class || target == int.class)) return true;
            return false;
        }
        @Override public Object convert(Object source, Class<?> target) {
            if (source == null) return null;
            if (target.isInstance(source)) return source;
            if (source instanceof String && (target == Integer.class || target == int.class)) {
                return Integer.valueOf((String) source);
            }
            if (source instanceof Long && (target == Integer.class || target == int.class)) {
                return ((Long) source).intValue();
            }
            // fallback – return source unchanged
            return source;
        }
    }

    /** Simple POJO used for injector testing. */
    public static class SampleBean {
        public int number;
        public String text;
    }

    /**
     * Subclass exposing protected methods of MapResolver for testing.
     */
    private static class TestableMapResolver extends MapResolver {
        TestableMapResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        // expose protected methods as public for the test suite
        @Override public void traverseArray(JsonObject jsonObj) { super.traverseArray(jsonObj); }

        @Override protected void traverseCollection(JsonObject jsonObj) { super.traverseCollection(jsonObj); }

        @Override protected Object resolveArray(Type suggestedType, List<Object> list) {
            return super.resolveArray(suggestedType, list);
        }

        @Override protected void readWithFactoryIfExists(Object o, Type compType) { /* not used */ }
    }

    /* ----------------------------------------------------------------------
     * Helper methods to build injectors.
     * ---------------------------------------------------------------------- */

    private static Injector createInjectorForField(Class<?> clazz, String fieldName) throws Exception {
        Field f = clazz.getDeclaredField(fieldName);
        return Injector.create(f, "unique-" + fieldName);
    }

    /* ----------------------------------------------------------------------
     * Tests for traverseFields
     * ---------------------------------------------------------------------- */

    @Test
    public void testTraverseFields_nullValueIsPreserved() throws Exception {
        SampleBean bean = new SampleBean();
        JsonObject json = new JsonObject();
        json.setTarget(bean);
        json.put("missing", null); // field does not exist – should stay null

        TestableMapResolver resolver = new TestableMapResolver(
                new StubReadOptions(null), new StubReferenceTracker(), new StubConverter());

        resolver.traverseFields(json);
        assertTrue(json.containsKey("missing"));
        assertNull(json.get("missing"));
    }

    @Test
    public void testTraverseFields_arrayIsHandledAndPushed() throws Exception {
        SampleBean bean = new SampleBean();
        JsonObject json = new JsonObject();
        json.setTarget(bean);
        Object[] arr = new Object[]{ "a", "b" };
        json.put("arrayField", arr);

        TestableMapResolver resolver = new TestableMapResolver(
                new StubReadOptions(null), new StubReferenceTracker(), new StubConverter());

        resolver.traverseFields(json);
        assertSame(arr, json.get("arrayField"));
        // The internal stack push cannot be examined directly, but we ensure no exception occurs.
    }

    @Test
    public void testTraverseFields_injectorTypeConversion() throws Exception {
        SampleBean bean = new SampleBean();
        JsonObject json = new JsonObject();
        json.setTarget(bean);

        // put a String that should be converted to int via injector
        json.put("number", "42");

        Map<String, Injector> injMap = new HashMap<>();
        injMap.put("number", createInjectorForField(SampleBean.class, "number"));

        TestableMapResolver resolver = new TestableMapResolver(
                new StubReadOptions(injMap), new StubReferenceTracker(), new StubConverter());

        resolver.traverseFields(json);
        Object result = json.get("number");
        assertTrue(result instanceof Integer);
        assertEquals(42, result);
    }

    @Test
    public void testTraverseFields_referenceResolution() throws Exception {
        SampleBean bean = new SampleBean();
        JsonObject json = new JsonObject();
        json.setTarget(bean);

        // Create a referenced object
        JsonObject targetRef = new JsonObject();
        targetRef.put("someKey", "someValue");

        // Put a JsonObject that contains a @ref entry
        JsonObject refHolder = new JsonObject();
        refHolder.put("@ref", 99L); // simulate reference id

        StubReferenceTracker tracker = new StubReferenceTracker();
        tracker.put(99L, targetRef);

        json.put("refField", refHolder);

        TestableMapResolver resolver = new TestableMapResolver(
                new StubReadOptions(null), tracker, new StubConverter());

        resolver.traverseFields(json);
        Object resolved = json.get("refField");
        assertSame(targetRef, resolved);
    }

    @Test
    public void testTraverseFields_nonReferenceableClassConversion() throws Exception {
        SampleBean bean = new SampleBean();
        JsonObject json = new JsonObject();
        json.setTarget(bean);
        json.put("text", "hello");

        // Create a custom ReadOptions that treats String as non‑referenceable
        ReadOptions ro = new StubReadOptions(null) {
            @Override public boolean isNonReferenceableClass(Class<?> clazz) {
                return clazz == String.class;
            }
        };

        // No injector needed – the JsonObject itself is the value
        JsonObject inner = new JsonObject();
        inner.setValue("hello");
        json.put("text", inner);

        TestableMapResolver resolver = new TestableMapResolver(ro, new StubReferenceTracker(), new StubConverter());

        resolver.traverseFields(json);
        // Since the field type is non‑referenceable, the inner JsonObject's value should be
        // converted (String stays String) and the original entry should be unchanged.
        Object after = json.get("text");
        assertTrue(after instanceof JsonObject);
        assertEquals("hello", ((JsonObject) after).getValue());
    }

    /* ----------------------------------------------------------------------
     * Tests for traverseArray (nested array handling)
     * ---------------------------------------------------------------------- */

    @Test
    public void testTraverseArray_simpleConversion() throws Exception {
        // Build a JsonObject that represents an array of numbers (as Longs)
        JsonObject json = new JsonObject();
        json.setItems(new Object[]{ 1L, 2L, 3L });

        TestableMapResolver resolver = new TestableMapResolver(
                new StubReadOptions(null), new StubReferenceTracker(), new StubConverter());

        resolver.traverseArray(json);

        // After processing, the target should be the same array (no explicit target set)
        Object[] result = json.getItems();
        assertArrayEquals(new Object[]{1L, 2L, 3L}, result);
    }

    @Test
    public void testTraverseArray_nestedJsonObjectArray() throws Exception {
        // Outer array contains a JsonObject that itself represents an inner array
        JsonObject inner = new JsonObject();
        inner.setItems(new Object[]{ "10", "20" }); // strings that should be left as‑is

        JsonObject outer = new JsonObject();
        outer.setItems(new Object[]{ inner });

        TestableMapResolver resolver = new TestableMapResolver(
                new StubReadOptions(null), new StubReferenceTracker(), new StubConverter());

        resolver.traverseArray(outer);

        // The outer JsonObject should now have a finished flag (internal) and the inner
        // JsonObject should have been pushed onto the resolver stack – we cannot inspect the stack,
        // but we can assert that no exception was thrown and the original structure remains.
        assertEquals(1, outer.getItems().length);
        assertTrue(outer.getItems()[0] instanceof JsonObject);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTraverseArray_missingReferenceThrows() throws Exception {
        JsonObject refHolder = new JsonObject();
        refHolder.put("@ref", 123L); // reference id that does not exist

        JsonObject json = new JsonObject();
        json.setItems(new Object[]{ refHolder });

        TestableMapResolver resolver = new TestableMapResolver(
                new StubReadOptions(null), new StubReferenceTracker(), new StubConverter());

        resolver.traverseArray(json); // should throw because reference id is absent
    }

    /* ----------------------------------------------------------------------
     * Tests for resolveArray
     * ---------------------------------------------------------------------- */

    @Test
    public void testResolveArray_withNullSuggestedTypeReturnsObjectArray() {
        TestableMapResolver resolver = new TestableMapResolver(
                new StubReadOptions(null), new StubReferenceTracker(), new StubConverter());

        List<Object> list = Arrays.asList(1, "a", true);
        Object result = resolver.resolveArray(null, list);
        assertTrue(result instanceof Object[]);
        assertArrayEquals(new Object[]{1, "a", true}, (Object[]) result);
    }

    @Test
    public void testResolveArray_withArraySuggestedTypeCreatesTypedArray() {
        TestableMapResolver resolver = new TestableMapResolver(
                new StubReadOptions(null), new StubReferenceTracker(), new StubConverter());

        List<Object> list = Arrays.asList(1, 2, 3);
        // Use int[].class as the suggested Type
        Object result = resolver.resolveArray(int[].class, list);
        assertTrue(result instanceof int[]);
        assertArrayEquals(new int[]{1, 2, 3}, (int[]) result);
    }

    @Test
    public void testResolveArray_withCollectionSuggestedTypeCreatesCollection() {
        TestableMapResolver resolver = new TestableMapResolver(
                new StubReadOptions(null), new StubReferenceTracker(), new StubConverter());

        List<Object> list = Arrays.asList("x", "y");
        // Suggest a List type
        Object result = resolver.resolveArray(List.class, list);
        // The method returns a JsonObject wrapper when a Collection is created
        assertTrue(result instanceof JsonObject);
        JsonObject wrapper = (JsonObject) result;
        assertNotNull(wrapper.getTarget());
        assertTrue(wrapper.getTarget() instanceof List);
        List<?> targetList = (List<?>) wrapper.getTarget();
        assertEquals(list, targetList);
    }

    /* ----------------------------------------------------------------------
     * Tests for traverseCollection – basic collection handling.
     * ---------------------------------------------------------------------- */

    @Test
    public void testTraverseCollection_simpleElements() {
        JsonObject json = new JsonObject();
        json.setItems(new Object[]{ "one", 2L, true });
        json.setTarget(new ArrayList<>());

        TestableMapResolver resolver = new TestableMapResolver(
                new StubReadOptions(null), new StubReferenceTracker(), new StubConverter());

        resolver.traverseCollection(json);

        @SuppressWarnings("unchecked")
        List<Object> result = (List<Object>) json.getTarget();
        assertEquals(3, result.size());
        assertEquals("one", result.get(0));
        assertEquals(2L, result.get(1));
        assertEquals(true, result.get(2));
    }

    @Test
    public void testTraverseCollection_withReferenceElements() {
        // Prepare referenced object
        JsonObject refObj = new JsonObject();
        refObj.put("value", "refValue");

        StubReferenceTracker tracker = new StubReferenceTracker();
        tracker.put(55L, refObj);

        // Element that contains a @ref entry
        JsonObject holder = new JsonObject();
        holder.put("@ref", 55L);

        JsonObject json = new JsonObject();
        json.setItems(new Object[]{ holder });
        json.setTarget(new ArrayList<>());

        TestableMapResolver resolver = new TestableMapResolver(
                new StubReadOptions(null), tracker, new StubConverter());

        resolver.traverseCollection(json);

        @SuppressWarnings("unchecked")
        List<Object> result = (List<Object>) json.getTarget();
        assertEquals(1, result.size());
        assertSame(refObj, result.get(0));
    }
}
