package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.TypeUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class MapResolverTest {

    /* ----------------------------------------------------------------------
     * Simple stub implementations for the required collaborators.
     * ---------------------------------------------------------------------- */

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
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return injectorMap; }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) {
            JsonObject obj = map.get(id);
            if (obj == null) throw new IllegalArgumentException("Missing reference " + id);
            return obj;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    private static class StubConverter implements Converter {
        @Override public boolean isConversionSupportedFor(Class<?> sourceClass, Class<?> targetClass) {
            // Simple support: same type, primitive wrappers, Long→Integer, Double→Float, etc.
            if (targetClass.isAssignableFrom(sourceClass)) return true;
            if (sourceClass == Long.class && (targetClass == Integer.class || targetClass == Short.class || targetClass == Byte.class))
                return true;
            if (sourceClass == Double.class && (targetClass == Float.class))
                return true;
            return false;
        }

        @Override public Object convert(Object source, Class<?> targetClass) {
            if (source == null) return null;
            if (targetClass.isAssignableFrom(source.getClass())) return source;
            if (source instanceof Long) {
                Long l = (Long) source;
                if (targetClass == Integer.class) return l.intValue();
                if (targetClass == Short.class) return l.shortValue();
                if (targetClass == Byte.class) return l.byteValue();
            }
            if (source instanceof Double) {
                Double d = (Double) source;
                if (targetClass == Float.class) return d.floatValue();
            }
            // fallback – attempt cast
            return targetClass.cast(source);
        }
    }

    /* ----------------------------------------------------------------------
     * Concrete subclass exposing the protected constructor.
     * ---------------------------------------------------------------------- */

    private static class TestMapResolver extends MapResolver {
        TestMapResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }
    }

    /* ----------------------------------------------------------------------
     * Helper to create an Injector for a given field.
     * ---------------------------------------------------------------------- */

    private static Injector makeInjectorForField(Class<?> clazz, String fieldName) throws Exception {
        Field f = clazz.getDeclaredField(fieldName);
        f.setAccessible(true);
        // Injector.create(Field, String) creates an injector with a unique name; we can reuse that.
        return Injector.create(f, fieldName);
    }

    private static class DummyTarget {
        public Integer intField;
        public String strField;
    }

    /* ----------------------------------------------------------------------
     * Tests for traverseFields
     * ---------------------------------------------------------------------- */

    @Test
    public void testTraverseFieldsHandlesNullAndArray() throws Exception {
        // No injectors needed for this test.
        TestMapResolver resolver = new TestMapResolver(new StubReadOptions(Collections.emptyMap()),
                new StubReferenceTracker(),
                new StubConverter());

        JsonObject jsonObj = new JsonObject();
        jsonObj.put("nullField", null);
        String[] arr = new String[]{"x", "y"};
        jsonObj.put("arrayField", arr);

        resolver.traverseFields(jsonObj);

        assertNull(jsonObj.get("nullField"));
        assertSame(arr, jsonObj.get("arrayField"));
    }

    @Test
    public void testTraverseFieldsInjectorConversionAndEmptyString() throws Exception {
        // Prepare injector map for "intField" (type Integer) and "strField" (type String)
        Map<String, Injector> injectors = new HashMap<>();
        injectors.put("intField", makeInjectorForField(DummyTarget.class, "intField"));
        injectors.put("strField", makeInjectorForField(DummyTarget.class, "strField"));

        StubReadOptions ro = new StubReadOptions(injectors);
        TestMapResolver resolver = new TestMapResolver(ro, new StubReferenceTracker(), new StubConverter());

        JsonObject jsonObj = new JsonObject();
        jsonObj.put("intField", Long.valueOf(42L)); // should be converted to Integer 42
        jsonObj.put("strField", "");               // empty string for non‑String field -> null

        resolver.traverseFields(jsonObj);

        assertEquals(Integer.valueOf(42), jsonObj.get("intField"));
        assertNull(jsonObj.get("strField"));
    }

    @Test
    public void testTraverseFieldsReferenceResolution() throws Exception {
        StubReferenceTracker tracker = new StubReferenceTracker();

        // The object that will be referenced
        JsonObject referenced = new JsonObject();
        referenced.put("@id", 123L);
        referenced.put("value", "hello");
        tracker.put(123L, referenced);

        // Main object containing a @ref to the above
        JsonObject main = new JsonObject();
        JsonObject refHolder = new JsonObject();
        refHolder.put("@ref", 123L);
        main.put("refField", refHolder);

        TestMapResolver resolver = new TestMapResolver(new StubReadOptions(Collections.emptyMap()),
                tracker,
                new StubConverter());

        resolver.traverseFields(main);

        Object result = main.get("refField");
        assertTrue("Result should be the same JsonObject instance from the tracker", result == referenced);
    }

    /* ----------------------------------------------------------------------
     * Tests for traverseArray
     * ---------------------------------------------------------------------- */

    @Test
    public void testTraverseArraySimpleConversion() throws Exception {
        // Target array of Longs, component type Long (no conversion needed)
        Long[] targetArray = new Long[2];
        JsonObject jsonObj = new JsonObject();
        jsonObj.setItems(new Object[]{ Long.valueOf(5L), Long.valueOf(10L) });
        jsonObj.setTarget(targetArray);

        TestMapResolver resolver = new TestMapResolver(new StubReadOptions(Collections.emptyMap()),
                new StubReferenceTracker(),
                new StubConverter());

        resolver.traverseArray(jsonObj);

        assertArrayEquals(new Long[]{5L, 10L}, targetArray);
    }

    @Test
    public void testTraverseArrayNestedArrayHandling() throws Exception {
        // Outer target is Object[1] where the element should become an array
        Object[] outerTarget = new Object[1];
        JsonObject outer = new JsonObject();
        // inner JsonObject representing an array [1,2]
        JsonObject inner = new JsonObject();
        inner.setItems(new Object[]{ Long.valueOf(1L), Long.valueOf(2L) });
        inner.setType(Object[].class); // mark as array
        outer.setItems(new Object[]{ inner });
        outer.setTarget(outerTarget);

        TestMapResolver resolver = new TestMapResolver(new StubReadOptions(Collections.emptyMap()),
                new StubReferenceTracker(),
                new StubConverter());

        resolver.traverseArray(outer);

        assertNotNull(outerTarget[0]);
        assertTrue("Nested element should be an array", outerTarget[0].getClass().isArray());
        Object[] nested = (Object[]) outerTarget[0];
        assertArrayEquals(new Object[]{ Long.valueOf(1L), Long.valueOf(2L) }, nested);
    }

    @Test
    public void testTraverseArrayReferenceInsideArray() throws Exception {
        StubReferenceTracker tracker = new StubReferenceTracker();

        JsonObject referenced = new JsonObject();
        referenced.put("@id", 777L);
        referenced.put("payload", "data");
        tracker.put(777L, referenced);

        JsonObject refHolder = new JsonObject();
        refHolder.put("@ref", 777L);

        JsonObject arrayObj = new JsonObject();
        arrayObj.setItems(new Object[]{ refHolder });
        Object[] target = new Object[1];
        arrayObj.setTarget(target);

        TestMapResolver resolver = new TestMapResolver(new StubReadOptions(Collections.emptyMap()),
                tracker,
                new StubConverter());

        resolver.traverseArray(arrayObj);

        assertSame(referenced, target[0]);
    }

    /* ----------------------------------------------------------------------
     * Tests for resolveArray
     * ---------------------------------------------------------------------- */

    @Test
    public void testResolveArrayWithNullSuggestedTypeReturnsObjectArray() {
        TestMapResolver resolver = new TestMapResolver(new StubReadOptions(Collections.emptyMap()),
                new StubReferenceTracker(),
                new StubConverter());

        List<Object> list = Arrays.asList("a", "b", "c");
        Object result = resolver.resolveArray(null, list);
        assertTrue(result instanceof JsonObject);
        JsonObject jo = (JsonObject) result;
        assertArrayEquals(new Object[]{"a", "b", "c"}, jo.getItems());
        // Since no type hint, target should be a plain Object[]
        assertTrue(jo.getTarget() instanceof Object[]);
        assertArrayEquals(new Object[]{"a", "b", "c"}, (Object[]) jo.getTarget());
    }

    @Test
    public void testResolveArrayWithArraySuggestedTypeCreatesTypedArray() {
        TestMapResolver resolver = new TestMapResolver(new StubReadOptions(Collections.emptyMap()),
                new StubReferenceTracker(),
                new StubConverter());

        List<Object> list = Arrays.asList("x", "y");
        Type suggested = String[].class;
        Object result = resolver.resolveArray(suggested, list);
        assertTrue(result instanceof JsonObject);
        JsonObject jo = (JsonObject) result;
        assertArrayEquals(new Object[]{"x", "y"}, jo.getItems());

        // Target should be a String[] of the same length
        assertTrue(jo.getTarget() instanceof String[]);
        assertArrayEquals(new String[]{"x", "y"}, (String[]) jo.getTarget());
    }

    @Test
    public void testResolveArrayWithCollectionSuggestedTypeCreatesCollection() {
        TestMapResolver resolver = new TestMapResolver(new StubReadOptions(Collections.emptyMap()),
                new StubReferenceTracker(),
                new StubConverter());

        List<Object> list = Arrays.asList(1, 2, 3);
        Type suggested = ArrayList.class; // raw type is a Collection
        Object result = resolver.resolveArray(suggested, list);
        assertTrue(result instanceof JsonObject);
        JsonObject jo = (JsonObject) result;
        assertArrayEquals(new Object[]{1, 2, 3}, jo.getItems());

        // Target should be a Collection (ArrayList)
        assertTrue(jo.getTarget() instanceof Collection);
        Collection<?> col = (Collection<?>) jo.getTarget();
        assertEquals(Arrays.asList(1, 2, 3), new ArrayList<>(col));
    }
}
