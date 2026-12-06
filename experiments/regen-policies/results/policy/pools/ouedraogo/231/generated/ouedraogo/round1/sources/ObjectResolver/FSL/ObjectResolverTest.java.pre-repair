package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.TypeUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.*;
import java.util.*;

import static org.junit.Assert.*;

public class ObjectResolverTest {

    /* ----------------------------------------------------------------------
     * Helper stub implementations for the library interfaces that are required
     * by ObjectResolver.  They provide the minimal behaviour needed for the
     * test cases – everything else returns sensible defaults.
     * ---------------------------------------------------------------------- */
    private static class StubReadOptions implements ReadOptions {
        private final Map<String, Injector> injectorMap = new HashMap<>();

        void addInjector(String name, Injector inj) {
            injectorMap.put(name, inj);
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
            JsonObject o = map.get(id);
            if (o == null) throw new IllegalArgumentException("Missing reference " + id);
            return o;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    private static class StubConverter implements Converter {
        @Override public boolean isSimpleTypeConversionSupported(Class<?> clazz) { return true; }
        @Override public boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target) { return true; }
        @Override public Object convert(Object source, Class<?> target) {
            // Very simple conversion: null -> default primitive value, otherwise identity
            if (source == null) {
                if (target == int.class) return 0;
                if (target == long.class) return 0L;
                if (target == boolean.class) return false;
                if (target == double.class) return 0.0;
                return null;
            }
            return source;
        }
        @Override public Object convert(Object source, Type target) { return source; }
    }

    /* ----------------------------------------------------------------------
     * A concrete subclass that simply forwards the protected constructor of
     * ObjectResolver.  It also exposes the protected fields that the tests need
     * to inspect via reflection.
     * ---------------------------------------------------------------------- */
    private static class TestObjectResolver extends ObjectResolver {
        TestObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        // expose the protected resolveArray for direct testing
        @Override
        protected Object resolveArray(Type suggestedType, List<Object> list) {
            return super.resolveArray(suggestedType, list);
        }

        // expose the protected readWithFactoryIfExists for direct testing
        @Override
        protected Object readWithFactoryIfExists(Object o, Type inferredType) {
            return super.readWithFactoryIfExists(o, inferredType);
        }

        // expose the protected traverseCollection
        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            super.traverseCollection(jsonObj);
        }

        // expose the protected traverseArray
        @Override
        protected void traverseArray(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }
    }

    /* ----------------------------------------------------------------------
     * Simple POJO used for field‑injection tests.
     * ---------------------------------------------------------------------- */
    public static class Sample {
        public int primitiveInt;
        public String text;
        public Sample nested;
    }

    /* ----------------------------------------------------------------------
     * Helper to obtain an Injector for a given field name.
     * ---------------------------------------------------------------------- */
    private static Injector getInjectorForField(Class<?> clazz, String fieldName) throws Exception {
        Field f = clazz.getDeclaredField(fieldName);
        f.setAccessible(true);
        return Injector.create(f, fieldName);
    }

    /* ----------------------------------------------------------------------
     * Test safeToString – normal object, null, and exception‑throwing object.
     * ---------------------------------------------------------------------- */
    @Test
    public void testSafeToString() throws Exception {
        // normal object
        assertEquals("hello", invokeSafeToString("hello"));
        // null handling
        assertEquals("null", invokeSafeToString(null));
        // object whose toString throws
        Object bad = new Object() {
            @Override public String toString() { throw new RuntimeException("boom"); }
        };
        assertEquals(bad.getClass().toString(), invokeSafeToString(bad));
    }

    private static String invokeSafeToString(Object o) throws Exception {
        Method m = ObjectResolver.class.getDeclaredMethod("safeToString", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(null, o);
    }

    /* ----------------------------------------------------------------------
     * Test assignField for primitive and reference types when RHS is null.
     * ---------------------------------------------------------------------- */
    @Test
    public void testAssignField_NullValues() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestObjectResolver resolver = new TestObjectResolver(ro, rt, cv);
        Sample target = new Sample();

        // injector for primitive int field
        Injector intInj = getInjectorForField(Sample.class, "primitiveInt");
        ro.addInjector("primitiveInt", intInj);
        // injector for String field
        Injector strInj = getInjectorForField(Sample.class, "text");
        ro.addInjector("text", strInj);

        JsonObject json = new JsonObject();
        json.put("primitiveInt", null);
        json.put("text", null);
        json.setTarget(target);

        resolver.traverseFields(json);

        // primitive int should be set to 0 (via StubConverter)
        assertEquals(0, target.primitiveInt);
        // String should be null
        assertNull(target.text);
    }

    /* ----------------------------------------------------------------------
     * Test assignField when RHS is a JsonObject with an explicit type.
     * ---------------------------------------------------------------------- */
    @Test
    public void testAssignField_JsonObjectWithExplicitType() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestObjectResolver resolver = new TestObjectResolver(ro, rt, cv);
        Sample target = new Sample();

        // injector for nested Sample field
        Injector nestedInj = getInjectorForField(Sample.class, "nested");
        ro.addInjector("nested", nestedInj);

        // Create a JsonObject that represents a Sample instance (type is Sample.class)
        JsonObject nestedJson = new JsonObject();
        nestedJson.setType(Sample.class);
        nestedJson.setTarget(new Sample()); // pre‑create the instance to simplify

        JsonObject root = new JsonObject();
        root.put("nested", nestedJson);
        root.setTarget(target);

        resolver.traverseFields(root);

        assertNotNull(target.nested);
        assertTrue(target.nested instanceof Sample);
    }

    /* ----------------------------------------------------------------------
     * Test resolveArray with an array type (String[]) – should create a proper
     * array and store it as the target of the returned JsonObject.
     * ---------------------------------------------------------------------- */
    @Test
    public void testResolveArray_WithArrayType() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestObjectResolver resolver = new TestObjectResolver(ro, rt, cv);

        List<Object> list = Arrays.asList("a", "b", "c");
        Type suggested = String[].class;

        Object result = resolver.resolveArray(suggested, list);
        assertTrue(result instanceof JsonObject);
        JsonObject json = (JsonObject) result;

        // target must be a String[] with the same contents
        Object target = json.getTarget();
        assertTrue(target instanceof String[]);
        String[] arr = (String[]) target;
        assertArrayEquals(new String[]{"a", "b", "c"}, arr);
    }

    /* ----------------------------------------------------------------------
     * Test resolveArray with null suggested type – should fall back to Object[].
     * ---------------------------------------------------------------------- */
    @Test
    public void testResolveArray_NullSuggestedType() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestObjectResolver resolver = new TestObjectResolver(ro, rt, cv);

        List<Object> list = Arrays.asList(1, "x", true);
        Object result = resolver.resolveArray(null, list);
        assertTrue(result instanceof Object[]);
        assertArrayEquals(new Object[]{1, "x", true}, (Object[]) result);
    }

    /* ----------------------------------------------------------------------
     * Test traverseArray – populates a primitive array from JsonObject items.
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseArray_PrimitiveArray() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestObjectResolver resolver = new TestObjectResolver(ro, rt, cv);

        // Prepare a JsonObject that wraps a String[] target
        String[] targetArray = new String[2];
        JsonObject json = new JsonObject();
        json.setTarget(targetArray);
        json.setItems(new Object[]{"hello", "world"});
        json.setType(String[].class);

        // invoke protected method via reflection
        Method m = TestObjectResolver.class.getDeclaredMethod("traverseArray", JsonObject.class);
        m.setAccessible(true);
        m.invoke(resolver, json);

        assertArrayEquals(new String[]{"hello", "world"}, targetArray);
    }

    /* ----------------------------------------------------------------------
     * Test traverseCollection – fills a List<Integer> from JsonObject items.
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseCollection_ListOfIntegers() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestObjectResolver resolver = new TestObjectResolver(ro, rt, cv);

        // Create a List target
        List<Integer> targetList = new ArrayList<>();

        // Parameterized type for List<Integer>
        Type listIntType = new TypeReference<List<Integer>>() {}.getType();

        JsonObject json = new JsonObject();
        json.setTarget(targetList);
        json.setItems(new Object[]{1, 2, 3});
        json.setType(listIntType);

        // invoke protected method via reflection
        Method m = TestObjectResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
        m.setAccessible(true);
        m.invoke(resolver, json);

        assertEquals(Arrays.asList(1, 2, 3), targetList);
    }

    /* ----------------------------------------------------------------------
     * Utility class to capture generic type information at runtime.
     * ---------------------------------------------------------------------- */
    private static abstract class TypeReference<T> {
        final Type getType() {
            ParameterizedType pt = (ParameterizedType) getClass().getGenericSuperclass();
            return pt.getActualTypeArguments()[0];
        }
    }
}
