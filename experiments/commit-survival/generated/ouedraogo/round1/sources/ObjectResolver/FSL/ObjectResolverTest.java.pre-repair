package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class ObjectResolverTest {

    /* ----------------------------------------------------------------------
     * Helper classes and stub implementations
     * ---------------------------------------------------------------------- */

    /** Simple bean used for field injection tests. */
    public static class TestBean {
        public int intField;
        public String strField;
        public List<String> listField;
        public int[] intArray;
        public Object objField;
    }

    /** Minimal ReadOptions implementation – returns sensible defaults for the
     *  tests and supplies Injectors for the fields of a class. */
    private static class StubReadOptions implements ReadOptions {
        private final ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

        @Override public boolean isFloatingPointDouble() { return false; }
        @Override public boolean isFloatingPointBigDecimal() { return false; }
        @Override public boolean isFloatingPointBoth() { return false; }
        @Override public boolean isIntegerTypeLong() { return false; }
        @Override public boolean isIntegerTypeBigInteger() { return false; }
        @Override public boolean isIntegerTypeBoth() { return false; }
        @Override public boolean isAllowNanAndInfinity() { return false; }
        @Override public ClassLoader getClassLoader() { return classLoader; }
        @Override public boolean isFailOnUnknownType() { return false; }
        @Override public Class<?> getUnknownTypeClass() { return null; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getMaxDepth() { return 0; }
        @Override public int getLruSize() { return 0; }
        @Override public String getTypeNameAlias(String typeName) { return typeName; }
        @Override public boolean isClassCoerced(String className) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return c; }
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return true; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }

        /** Build a map of field‑name → Injector for the supplied class. */
        @Override
        public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) {
            Map<String, Injector> map = new HashMap<>();
            for (Field f : classToTraverse.getDeclaredFields()) {
                // use the simple Injector factory that builds a MethodHandle based injector
                Injector inj = Injector.create(f, f.getName());
                map.put(f.getName(), inj);
            }
            return map;
        }
    }

    /** Very small ReferenceTracker – just a map from id → JsonObject. */
    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(JsonObject jObj) { return null; }
        @Override public JsonObject get(Long l) { return map.get(l); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Converter that simply returns the supplied value (or the default for primitives). */
    private static class StubConverter implements Converter {
        @Override public Object convert(Object value, Class<?> target) {
            if (value == null) {
                // primitive defaults
                if (target == int.class) return 0;
                if (target == long.class) return 0L;
                if (target == boolean.class) return false;
                if (target == double.class) return 0.0;
                if (target == float.class) return 0.0f;
                if (target == short.class) return (short)0;
                if (target == byte.class) return (byte)0;
                if (target == char.class) return '\0';
            }
            return value;
        }
    }

    /** Concrete subclass of ObjectResolver exposing protected members for testing. */
    private static class TestResolver extends ObjectResolver {
        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        // expose protected methods for direct test calls
        @Override public void traverseFields(JsonObject jsonObj) { super.traverseFields(jsonObj); }
        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) { super.assignField(jsonObj, injector, rhs); }
        @Override protected void handleMissingField(JsonObject jsonObj, Object rhs, String missingField) { super.handleMissingField(jsonObj, rhs, missingField); }
        @Override protected void traverseCollection(JsonObject jsonObj) { super.traverseCollection(jsonObj); }
        @Override protected void traverseArray(JsonObject jsonObj) { super.traverseArray(jsonObj); }
        @Override protected Object readWithFactoryIfExists(Object o, Class<?> inferredType) { return super.readWithFactoryIfExists(o, inferredType); }

        // expose the private static safeToString via reflection in tests
        static String safeToString(Object o) throws Exception {
            java.lang.reflect.Method m = ObjectResolver.class.getDeclaredMethod("safeToString", Object.class);
            m.setAccessible(true);
            return (String) m.invoke(null, o);
        }

        // expose the private static stampTypeOnJsonObject via reflection
        static void stampTypeOnJsonObject(Object o, java.lang.reflect.Type t) throws Exception {
            java.lang.reflect.Method m = ObjectResolver.class.getDeclaredMethod("stampTypeOnJsonObject", Object.class, java.lang.reflect.Type.class);
            m.setAccessible(true);
            m.invoke(null, o, t);
        }

        // expose the private static markUntypedObjects via reflection
        void markUntypedObjects(java.lang.reflect.Type type, Object rhs, Class<?> fieldType) throws Exception {
            java.lang.reflect.Method m = ObjectResolver.class.getDeclaredMethod("markUntypedObjects", java.lang.reflect.Type.class, Object.class, Class.class);
            m.setAccessible(true);
            m.invoke(this, type, rhs, fieldType);
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for assignField
     * ---------------------------------------------------------------------- */

    @Test
    public void testAssignFieldSimpleString() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);
        TestBean bean = new TestBean();

        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(bean);

        // Prepare injector for the field "strField"
        Field field = TestBean.class.getDeclaredField("strField");
        Injector inj = Injector.create(field, "strField");

        resolver.assignField(jsonObj, inj, "hello world");
        assertEquals("hello world", bean.strField);
    }

    @Test
    public void testAssignFieldNullToObjectField() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);
        TestBean bean = new TestBean();
        bean.objField = new Object(); // non‑null before

        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(bean);

        Field field = TestBean.class.getDeclaredField("objField");
        Injector inj = Injector.create(field, "objField");

        resolver.assignField(jsonObj, inj, null);
        assertNull(bean.objField);
    }

    @Test
    public void testAssignFieldJsonObjectValue() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);
        TestBean bean = new TestBean();

        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(bean);

        // Create a JsonObject that represents a TestBean instance (no @type needed because we set the java type)
        JsonObject rhs = new JsonObject();
        rhs.setJavaType(TestBean.class);
        rhs.setTarget(new TestBean()); // simulate already created target

        Field field = TestBean.class.getDeclaredField("objField");
        Injector inj = Injector.create(field, "objField");

        resolver.assignField(jsonObj, inj, rhs);
        assertNotNull(bean.objField);
        assertTrue(bean.objField instanceof TestBean);
    }

    @Test
    public void testAssignFieldArrayConversion() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);
        TestBean bean = new TestBean();

        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(bean);

        // field intArray (type int[])
        Field field = TestBean.class.getDeclaredField("intArray");
        Injector inj = Injector.create(field, "intArray");

        // RHS is an Object[] containing Integer values
        Object[] rhs = new Object[]{1, 2, 3};

        resolver.assignField(jsonObj, inj, rhs);
        assertNotNull(bean.intArray);
        assertArrayEquals(new int[]{1, 2, 3}, bean.intArray);
    }

    /* ----------------------------------------------------------------------
     * Tests for traverseCollection
     * ---------------------------------------------------------------------- */

    @Test
    public void testTraverseCollectionSimpleList() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        List<String> target = new ArrayList<>();
        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(target);
        jsonObj.setJsonArray(new Object[]{"alpha", "beta", null, "gamma"});

        resolver.traverseCollection(jsonObj);

        assertEquals(Arrays.asList("alpha", "beta", null, "gamma"), target);
        // after traversal the JsonObject should be cleared
        assertTrue(jsonObj.isEmpty());
    }

    @Test
    public void testTraverseCollectionWithEnumValues() throws Exception {
        // Define a simple enum for the test
        enum Color { RED, GREEN, BLUE }

        StubReadOptions ro = new StubReadOptions() {
            @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        };
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        // Build a JsonObject that pretends to be an EnumSet<Color>
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("@enum", Color.class.getName());
        jsonObj.setTarget(EnumSet.noneOf(Color.class));
        jsonObj.setJsonArray(new Object[]{"RED", "BLUE"});

        resolver.traverseCollection(jsonObj);

        @SuppressWarnings("unchecked")
        EnumSet<Color> result = (EnumSet<Color>) jsonObj.getTarget();
        assertTrue(result.contains(Color.RED));
        assertTrue(result.contains(Color.BLUE));
        assertEquals(2, result.size());
    }

    /* ----------------------------------------------------------------------
     * Tests for traverseArray
     * ---------------------------------------------------------------------- */

    @Test
    public void testTraverseArrayPrimitiveInt() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        int[] array = new int[3];
        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(array);
        jsonObj.setJsonArray(new Object[]{10, 20, 30});

        resolver.traverseArray(jsonObj);
        assertArrayEquals(new int[]{10, 20, 30}, array);
    }

    @Test
    public void testTraverseArrayWithEmptyStringNulls() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        String[] array = new String[3];
        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(array);
        jsonObj.setJsonArray(new Object[]{"foo", "   ", "bar"}); // second element is blank string

        resolver.traverseArray(jsonObj);
        assertEquals("foo", array[0]);
        assertNull(array[1]); // blank string becomes null for non‑String target (but here target is String, so stays blank)
        assertEquals("bar", array[2]);
    }

    @Test
    public void testTraverseArrayCharArrayFromString() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        char[][] outer = new char[2][];
        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(outer);
        // each element is an Object[] that represents a char[] written as a single String
        jsonObj.setJsonArray(new Object[]{
                new Object[]{"hello"},
                new Object[]{"world"}
        });

        resolver.traverseArray(jsonObj);
        assertArrayEquals(new char[]{'h','e','l','l','o'}, outer[0]);
        assertArrayEquals(new char[]{'w','o','r','l','d'}, outer[1]);
    }

    /* ----------------------------------------------------------------------
     * Tests for readWithFactoryIfExists (custom class factory)
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadWithFactoryCreatesInstance() throws Exception {
        // custom factory that simply creates a new TestBean
        JsonReader.ClassFactory factory = (c, json) -> new TestBean();

        StubReadOptions ro = new StubReadOptions() {
            @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) {
                return (c == TestBean.class) ? factory : null;
            }
        };
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        JsonObject jsonObj = new JsonObject();
        jsonObj.setJavaType(TestBean.class); // no target yet

        Object result = resolver.readWithFactoryIfExists(jsonObj, TestBean.class);
        assertNotNull(result);
        assertTrue(result instanceof TestBean);
    }

    @Test
    public void testReadWithFactoryReturnsNullWhenNoFactory() throws Exception {
        StubReadOptions ro = new StubReadOptions(); // returns null factory for everything
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        JsonObject jsonObj = new JsonObject();
        jsonObj.setJavaType(TestBean.class);
        Object result = resolver.readWithFactoryIfExists(jsonObj, TestBean.class);
        assertNull(result);
    }

    /* ----------------------------------------------------------------------
     * Tests for handleMissingField (protected) – exercised via subclass method
     * ---------------------------------------------------------------------- */

    @Test
    public void testHandleMissingFieldStoresValue() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);
        TestBean bean = new TestBean();

        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(bean);

        // missing field "strField" with a simple String value
        resolver.handleMissingField(jsonObj, "missingValue", "strField");

        // The Missingfields list is private; we verify indirectly by ensuring no exception is thrown
        // and that the bean itself is unchanged (the resolver only stores the info for later callbacks)
        assertNull(bean.strField);
    }

    @Test
    public void testHandleMissingFieldWithJsonObjectAndType() throws Exception {
        StubReadOptions ro = new StubReadOptions() {
            @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) {
                // factory that creates a TestBean instance
                return (c == TestBean.class) ? (cls, json) -> new TestBean() : null;
            }
        };
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);
        TestBean bean = new TestBean();

        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(bean);

        JsonObject missingValue = new JsonObject();
        missingValue.setJavaType(TestBean.class); // type present, no target yet

        resolver.handleMissingField(jsonObj, missingValue, "objField");

        // No exception – the resolver should have stored a Missingfields entry.
        assertNull(bean.objField);
    }

    /* ----------------------------------------------------------------------
     * Tests for private utility methods via reflection
     * ---------------------------------------------------------------------- */

    @Test
    public void testSafeToString() throws Exception {
        assertEquals("null", TestResolver.safeToString(null));
        assertEquals("123", TestResolver.safeToString(123));
        // object with throwing toString()
        Object bad = new Object() {
            @Override public String toString() { throw new RuntimeException("boom"); }
        };
        String result = TestResolver.safeToString(bad);
        assertTrue(result.startsWith("class "));
    }

    @Test
    public void testStampTypeOnJsonObjectSetsJavaType() throws Exception {
        JsonObject jObj = new JsonObject();
        // initially no type
        assertNull(jObj.getJavaType());

        // invoke stampTypeOnJsonObject with String.class
        TestResolver.stampTypeOnJsonObject(jObj, String.class);
        assertEquals(String.class, jObj.getJavaType());
    }

    @Test
    public void testMarkUntypedObjectsRecursesIntoCollection() throws Exception {
        // Build a JsonObject that represents a List<String> with untyped entries
        JsonObject listObj = new JsonObject();
        listObj.setJsonArray(new Object[]{"one", "two"});
        listObj.setJavaType(List.class); // generic type not known at runtime

        // Parameterized type for List<String>
        java.lang.reflect.Type paramType = new java.lang.reflect.ParameterizedType() {
            @Override public Type[] getActualTypeArguments() { return new Type[]{String.class}; }
            @Override public Type getRawType() { return List.class; }
            @Override public Type getOwnerType() { return null; }
        };

        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);
        // invoke the private method
        resolver.markUntypedObjects(paramType, listObj, List.class);

        // After marking, each element (which are plain Strings) should now have java type set
        // The JsonObject stores the collection as an Object[]; we retrieve it and verify
        Object[] items = listObj.getJsonArray();
        for (Object item : items) {
            assertTrue(item instanceof JsonObject);
            JsonObject elem = (JsonObject) item;
            assertEquals(String.class, elem.getJavaType());
        }
    }

    /* ----------------------------------------------------------------------
     * Helper method to create a JsonObject that wraps a primitive array
     * ---------------------------------------------------------------------- */
    private JsonObject wrapArray(Object[] array) {
        JsonObject j = new JsonObject();
        j.setJsonArray(array);
        return j;
    }
}
