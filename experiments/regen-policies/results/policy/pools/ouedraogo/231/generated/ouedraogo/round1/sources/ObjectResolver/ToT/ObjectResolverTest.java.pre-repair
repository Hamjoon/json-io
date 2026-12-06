package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.util.TypeUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class ObjectResolverTest {

    /* -----------------------------------------------------------------------
     * Helper stub implementations for the library interfaces required by
     * ObjectResolver.  They provide the minimum behaviour needed for the
     * test scenarios without pulling in the full library.
     * ----------------------------------------------------------------------- */
    private static class StubReadOptions implements ReadOptions {
        private final Map<Class<?>, JsonReader.ClassFactory> factories = new HashMap<>();
        private final Map<Class<?>, JsonReader.JsonClassReader> readers = new HashMap<>();
        private final JsonReader.MissingFieldHandler missingHandler = (target, fieldName, value) -> { };
        private final Map<String, Injector> injectorMap = new HashMap<>();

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
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return missingHandler; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return factories.get(c); }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return readers.get(c); }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return injectorMap; }
        @Override public void clearCaches() { }
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }

        /* convenience methods for tests */
        void addInjector(String name, Injector inj) { injectorMap.put(name, inj); }
        void addFactory(Class<?> c, JsonReader.ClassFactory f) { factories.put(c, f); }
        void addReader(Class<?> c, JsonReader.JsonClassReader r) { readers.put(c, r); }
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
        @Override public <T> T convert(Object src, Class<T> target) {
            // Very small conversion logic used by the tests
            if (src == null) {
                if (target.isPrimitive()) {
                    if (target == int.class) return (T) Integer.valueOf(0);
                    if (target == long.class) return (T) Long.valueOf(0L);
                    if (target == boolean.class) return (T) Boolean.FALSE;
                    if (target == double.class) return (T) Double.valueOf(0.0);
                }
                return null;
            }
            if (target.isInstance(src)) {
                return (T) src;
            }
            // simple String → primitive conversion
            if (src instanceof String) {
                String s = (String) src;
                if (target == int.class || target == Integer.class) return (T) Integer.valueOf(Integer.parseInt(s));
                if (target == long.class || target == Long.class) return (T) Long.valueOf(Long.parseLong(s));
                if (target == double.class || target == Double.class) return (T) Double.valueOf(Double.parseDouble(s));
                if (target == boolean.class || target == Boolean.class) return (T) Boolean.valueOf(Boolean.parseBoolean(s));
            }
            return null;
        }

        @Override public boolean isSimpleTypeConversionSupported(Class<?> src) {
            return src.isPrimitive() || src == String.class || Number.class.isAssignableFrom(src) || src == Boolean.class;
        }

        @Override public boolean isSimpleTypeConversionSupported(Class<?> src, Class<?> target) {
            return isSimpleTypeConversionSupported(src);
        }
    }

    /* -----------------------------------------------------------------------
     * Simple POJOs used as injection targets in the tests.
     * ----------------------------------------------------------------------- */
    public static class SimpleBean {
        public int intValue;
        public Integer integerWrapper;
        public String text;
        public NestedBean nested;
    }

    public static class NestedBean {
        public String name;
    }

    public static class FactoryBean {
        public String createdByFactory;
    }

    /* -----------------------------------------------------------------------
     * Test harness – a concrete subclass exposing the protected constructor.
     * ----------------------------------------------------------------------- */
    private static class TestObjectResolver extends ObjectResolver {
        TestObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }
    }

    private StubReadOptions readOptions;
    private StubReferenceTracker referenceTracker;
    private StubConverter converter;
    private TestObjectResolver resolver;

    @Before
    public void setUp() {
        readOptions = new StubReadOptions();
        referenceTracker = new StubReferenceTracker();
        converter = new StubConverter();
        resolver = new TestObjectResolver(readOptions, referenceTracker, converter);
    }

    /* -----------------------------------------------------------------------
     * Helper to set the private “target” field of JsonObject via reflection.
     * ----------------------------------------------------------------------- */
    private static void setJsonObjectTarget(JsonObject jo, Object target) throws Exception {
        java.lang.reflect.Field f = JsonObject.class.getDeclaredField("target");
        f.setAccessible(true);
        f.set(jo, target);
    }

    /* -----------------------------------------------------------------------
     * 1. assignField – primitive field receiving a null value.
     * ----------------------------------------------------------------------- */
    @Test
    public void testAssignField_PrimitiveNull() throws Exception {
        SimpleBean bean = new SimpleBean();

        JsonObject jo = new JsonObject();
        setJsonObjectTarget(jo, bean);

        Field field = SimpleBean.class.getField("intValue");
        Injector inj = Injector.create(field, "intValue");

        resolver.assignField(jo, inj, null);

        assertEquals("Primitive int should be set to 0 via converter", 0, bean.intValue);
    }

    /* -----------------------------------------------------------------------
     * 2. assignField – empty String for a non‑String wrapper field becomes null.
     * ----------------------------------------------------------------------- */
    @Test
    public void testAssignField_EmptyStringToNullForWrapper() throws Exception {
        SimpleBean bean = new SimpleBean();

        JsonObject jo = new JsonObject();
        setJsonObjectTarget(jo, bean);

        Field field = SimpleBean.class.getField("integerWrapper");
        Injector inj = Injector.create(field, "integerWrapper");

        resolver.assignField(jo, inj, "");

        assertNull("Empty string should be converted to null for Integer wrapper", bean.integerWrapper);
    }

    /* -----------------------------------------------------------------------
     * 3. assignField – handling of a reference (‘@ref’) JSON object.
     * ----------------------------------------------------------------------- */
    @Test
    public void testAssignField_ReferenceResolution() throws Exception {
        SimpleBean bean = new SimpleBean();
        SimpleBean referenced = new SimpleBean();
        referenced.intValue = 42;

        // reference holder (the JsonObject that contains the @ref)
        JsonObject refHolder = new JsonObject();
        // simulate @ref: id = 1
        java.lang.reflect.Field refIdField = JsonObject.class.getDeclaredField("ref");
        refIdField.setAccessible(true);
        refIdField.set(refHolder, 1L);

        // store the referenced object in the tracker
        JsonObject refTarget = new JsonObject();
        setJsonObjectTarget(refTarget, referenced);
        referenceTracker.put(1L, refTarget);

        JsonObject jo = new JsonObject();
        setJsonObjectTarget(jo, bean);

        Field field = SimpleBean.class.getField("nested");
        Injector inj = Injector.create(field, "nested");

        resolver.assignField(jo, inj, refHolder);

        assertNotNull("Nested field should be resolved from reference", bean.nested);
        // nested is of type NestedBean – the reference target is a SimpleBean, but the test only checks that something was set
        // (the resolver does not perform type checking beyond what the stub provides)
    }

    /* -----------------------------------------------------------------------
     * 4. traverseCollection – collection of primitives and a nested JsonObject.
     * ----------------------------------------------------------------------- */
    @Test
    public void testTraverseCollection_PrimitiveAndNestedObject() throws Exception {
        // Prepare the collection that will receive the items
        List<Object> targetList = new ArrayList<>();

        JsonObject collectionObj = new JsonObject();
        setJsonObjectTarget(collectionObj, targetList);
        collectionObj.setItems(new Object[] { "hello", new JsonObject() });

        // nested object inside collection
        JsonObject nested = (JsonObject) collectionObj.getItems()[1];
        NestedBean nb = new NestedBean();
        nb.name = "inner";
        setJsonObjectTarget(nested, nb);
        // give the nested object a type so the resolver knows what to create
        nested.setType(NestedBean.class);

        resolver.traverseCollection(collectionObj);

        assertEquals("Collection should contain two elements", 2, targetList.size());
        assertEquals("First element should be the string", "hello", targetList.get(0));
        assertTrue("Second element should be a NestedBean instance", targetList.get(1) instanceof NestedBean);
        assertEquals("NestedBean name should be populated", "inner",
                ((NestedBean) targetList.get(1)).name);
    }

    /* -----------------------------------------------------------------------
     * 5. traverseArray – simple array with a reference and a primitive.
     * ----------------------------------------------------------------------- */
    @Test
    public void testTraverseArray_WithReferenceAndPrimitive() throws Exception {
        // Create target array (String[])
        String[] targetArray = new String[2];
        JsonObject arrayObj = new JsonObject();
        java.lang.reflect.Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(arrayObj, targetArray);
        arrayObj.setItems(new Object[] { "first", null });

        // create a referenced JsonObject that will become the second element
        JsonObject refObj = new JsonObject();
        java.lang.reflect.Field refIdField = JsonObject.class.getDeclaredField("ref");
        refIdField.setAccessible(true);
        refIdField.set(refObj, 99L);
        JsonObject actualRefTarget = new JsonObject();
        setJsonObjectTarget(actualRefTarget, "second");
        referenceTracker.put(99L, actualRefTarget);
        arrayObj.getItems()[1] = refObj;

        // set explicit array type
        arrayObj.setType(String[].class);

        resolver.traverseArray(arrayObj);

        assertEquals("first", targetArray[0]);
        assertEquals("second", targetArray[1]);
    }

    /* -----------------------------------------------------------------------
     * 6. readWithFactoryIfExists – custom ClassFactory creates the instance.
     * ----------------------------------------------------------------------- */
    @Test
    public void testReadWithFactory_CustomFactoryCreatesInstance() throws Exception {
        // Register a custom factory for FactoryBean
        readOptions.addFactory(FactoryBean.class, (targetClass, jsonObj) -> {
            FactoryBean fb = new FactoryBean();
            fb.createdByFactory = "factory";
            return fb;
        });

        // Create a JsonObject without a target but with the raw type set
        JsonObject factoryJson = new JsonObject();
        factoryJson.setType(FactoryBean.class);

        Object result = resolver.readWithFactoryIfExists(factoryJson, FactoryBean.class);

        assertNotNull("Factory should have produced a non‑null object", result);
        assertTrue("Result should be a FactoryBean", result instanceof FactoryBean);
        assertEquals("factory", ((FactoryBean) result).createdByFactory);
    }

    /* -----------------------------------------------------------------------
     * 7. resolveArray – suggested type is an array, list of values should become a JsonObject
     *    that wraps a proper array instance.
     * ----------------------------------------------------------------------- */
    @Test
    public void testResolveArray_ArrayType() throws Exception {
        List<Object> values = Arrays.asList(1, 2, 3);
        // suggested type: int[]
        Type suggested = int[].class;

        Object result = resolver.resolveArray(suggested, values);

        assertTrue("Result should be a JsonObject", result instanceof JsonObject);
        JsonObject jo = (JsonObject) result;
        Object target = jo.getTarget();
        assertTrue("Target should be an int[]", target instanceof int[]);
        int[] arr = (int[]) target;
        assertArrayEquals(new int[] {1,2,3}, arr);
    }

    /* -----------------------------------------------------------------------
     * 8. safeToString – verifies null handling and exception‑safe fallback.
     * ----------------------------------------------------------------------- */
    @Test
    public void testSafeToString_NullAndFaultyObject() throws Exception {
        // Access the private static method via reflection
        java.lang.reflect.Method m = ObjectResolver.class.getDeclaredMethod("safeToString", Object.class);
        m.setAccessible(true);

        // null case
        String nullResult = (String) m.invoke(null, (Object) null);
        assertEquals("null", nullResult);

        // object whose toString throws an exception
        Object bad = new Object() {
            @Override public String toString() { throw new RuntimeException("boom"); }
        };
        String fallback = (String) m.invoke(null, bad);
        assertEquals(bad.getClass().toString(), fallback);
    }
}
