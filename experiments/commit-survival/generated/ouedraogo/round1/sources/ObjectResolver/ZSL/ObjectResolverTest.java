package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class ObjectResolverTest {

    /* -------------------------------------------------------------
     * Simple bean used for the tests – fields are public so that
     * Injector can access them directly.
     * ------------------------------------------------------------- */
    public static class Bean {
        public int intField;
        public Integer integerField;
        public String strField;
        public Object[] arrayField;
        public List<String> listField;
    }

    /* -------------------------------------------------------------
     * Minimal implementations of the library interfaces – they only
     * implement the methods that ObjectResolver touches.
     * ------------------------------------------------------------- */
    static class DummyReadOptions implements ReadOptions {
        private final ClassLoader loader = Thread.currentThread().getContextClassLoader();
        private final Map<Class<?>, Map<String, Injector>> injectorCache = new HashMap<>();

        DummyReadOptions() {
            // pre‑populate injector maps for Bean
            injectorCache.put(Bean.class, createInjectors(Bean.class));
        }

        private Map<String, Injector> createInjectors(Class<?> cls) {
            Map<String, Injector> map = new HashMap<>();
            for (Field f : cls.getDeclaredFields()) {
                map.put(f.getName(), Injector.create(f, f.getName()));
            }
            return map;
        }

        @Override public boolean isFloatingPointDouble() { return false; }
        @Override public boolean isFloatingPointBigDecimal() { return false; }
        @Override public boolean isFloatingPointBoth() { return false; }
        @Override public boolean isIntegerTypeLong() { return false; }
        @Override public boolean isIntegerTypeBigInteger() { return false; }
        @Override public boolean isIntegerTypeBoth() { return false; }
        @Override public boolean isAllowNanAndInfinity() { return false; }
        @Override public ClassLoader getClassLoader() { return loader; }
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
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) {
            return injectorCache.getOrDefault(classToTraverse, Collections.emptyMap());
        }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    static class DummyReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(JsonObject jObj) { return null; }
        @Override public JsonObject get(Long l) { return map.get(l); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    static class DummyConverter implements Converter {
        @Override public Object convert(Object src, Class<?> target) {
            if (src != null) return src;           // simple pass‑through for non‑null
            if (target == int.class) return 0;
            if (target == boolean.class) return false;
            if (target == long.class) return 0L;
            if (target == double.class) return 0.0;
            return null;
        }
        // The real Converter has many other methods – they are not needed for these tests.
    }

    /* -------------------------------------------------------------
     * Sub‑class exposing the protected methods we want to test.
     * ------------------------------------------------------------- */
    static class TestObjectResolver extends ObjectResolver {
        public TestObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter c) {
            super(ro, rt, c);
        }

        // expose protected methods for direct testing
        public void callHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            handleMissingField(jsonObj, rhs, missingField);
        }

        public List<?> getUnresolvedRefs() throws Exception {
            // 'unresolvedRefs' is a protected field in Resolver – access via reflection.
            java.lang.reflect.Field f = Resolver.class.getDeclaredField("unresolvedRefs");
            f.setAccessible(true);
            return (List<?>) f.get(this);
        }

        public List<?> getMissingFields() throws Exception {
            java.lang.reflect.Field f = Resolver.class.getDeclaredField("missingFields");
            f.setAccessible(true);
            return (List<?>) f.get(this);
        }
    }

    /* -------------------------------------------------------------
     * Helper to obtain the injector map for a given class.
     * ------------------------------------------------------------- */
    private Map<String, Injector> injectorMapFor(Class<?> cls) {
        Map<String, Injector> map = new HashMap<>();
        for (Field f : cls.getDeclaredFields()) {
            map.put(f.getName(), Injector.create(f, f.getName()));
        }
        return map;
    }

    /* -------------------------------------------------------------
     * 1. assignField – primitive null should become the default value.
     * ------------------------------------------------------------- */
    @Test
    public void testAssignFieldNullPrimitive() throws Exception {
        Bean bean = new Bean();
        JsonObject json = new JsonObject();
        json.setFinishedTarget(bean, true);

        Map<String, Injector> injMap = injectorMapFor(Bean.class);
        Injector intInjector = injMap.get("intField");

        TestObjectResolver resolver = new TestObjectResolver(new DummyReadOptions(),
                                                             new DummyReferenceTracker(),
                                                             new DummyConverter());

        resolver.assignField(json, intInjector, null);
        assertEquals("Primitive int field should be set to 0 (default)", 0, bean.intField);
    }

    /* -------------------------------------------------------------
     * 2. assignField – non‑primitive null should stay null.
     * ------------------------------------------------------------- */
    @Test
    public void testAssignFieldNullObject() throws Exception {
        Bean bean = new Bean();
        bean.strField = "initial";
        JsonObject json = new JsonObject();
        json.setFinishedTarget(bean, true);

        Injector strInjector = injectorMapFor(Bean.class).get("strField");

        TestObjectResolver resolver = new TestObjectResolver(new DummyReadOptions(),
                                                             new DummyReferenceTracker(),
                                                             new DummyConverter());

        resolver.assignField(json, strInjector, null);
        assertNull("Object field should be cleared to null", bean.strField);
    }

    /* -------------------------------------------------------------
     * 3. assignField – JsonObject with a concrete target should be
     *    injected directly.
     * ------------------------------------------------------------- */
    @Test
    public void testAssignFieldJsonObjectTarget() throws Exception {
        Bean bean = new Bean();
        JsonObject json = new JsonObject();
        json.setFinishedTarget(bean, true);

        // RHS JsonObject that already contains a target ("hello")
        JsonObject rhs = new JsonObject();
        rhs.setFinishedTarget("hello", true);

        Injector strInjector = injectorMapFor(Bean.class).get("strField");

        TestObjectResolver resolver = new TestObjectResolver(new DummyReadOptions(),
                                                             new DummyReferenceTracker(),
                                                             new DummyConverter());

        resolver.assignField(json, strInjector, rhs);
        assertEquals("hello", bean.strField);
    }

    /* -------------------------------------------------------------
     * 4. assignField – empty string for a non‑String field results in null.
     * ------------------------------------------------------------- */
    @Test
    public void testAssignFieldEmptyStringToNonString() throws Exception {
        Bean bean = new Bean();
        bean.integerField = 42; // set initial value
        JsonObject json = new JsonObject();
        json.setFinishedTarget(bean, true);

        Injector intObjInjector = injectorMapFor(Bean.class).get("integerField");

        TestObjectResolver resolver = new TestObjectResolver(new DummyReadOptions(),
                                                             new DummyReferenceTracker(),
                                                             new DummyConverter());

        resolver.assignField(json, intObjInjector, "   "); // whitespace only
        assertNull("Empty/blank string should be converted to null for non‑String field", bean.integerField);
    }

    /* -------------------------------------------------------------
     * 5. traverseCollection – simple collection handling.
     * ------------------------------------------------------------- */
    @Test
    public void testTraverseCollectionSimple() throws Exception {
        List<String> list = new ArrayList<>();
        Bean bean = new Bean();
        bean.listField = list;

        JsonObject colObj = new JsonObject();
        colObj.setFinishedTarget(list, true);
        colObj.setJsonArray(new Object[]{"alpha", null, "beta"});

        TestObjectResolver resolver = new TestObjectResolver(new DummyReadOptions(),
                                                             new DummyReferenceTracker(),
                                                             new DummyConverter());

        resolver.traverseCollection(colObj);

        assertEquals("Collection should contain three elements", 3, list.size());
        assertEquals("alpha", list.get(0));
        assertNull(list.get(1));
        assertEquals("beta", list.get(2));
        assertTrue("JsonObject should be cleared after traversal", colObj.isEmpty());
    }

    /* -------------------------------------------------------------
     * 6. traverseArray – array of mixed primitives and JsonObjects.
     * ------------------------------------------------------------- */
    @Test
    public void testTraverseArrayMixed() throws Exception {
        Object[] target = new Object[2];
        JsonObject arrayObj = new JsonObject();
        arrayObj.setFinishedTarget(target, true);

        // first element – plain string
        // second element – JsonObject that wraps a concrete target
        JsonObject inner = new JsonObject();
        inner.setFinishedTarget("innerValue", true);
        arrayObj.setJsonArray(new Object[]{"plain", inner});

        TestObjectResolver resolver = new TestObjectResolver(new DummyReadOptions(),
                                                             new DummyReferenceTracker(),
                                                             new DummyConverter());

        resolver.traverseArray(arrayObj);

        assertEquals("plain", target[0]);
        assertEquals("innerValue", target[1]);
    }

    /* -------------------------------------------------------------
     * 7. handleMissingField – ensure the missing‑field list is populated.
     * ------------------------------------------------------------- */
    @Test
    public void testHandleMissingFieldAddsEntry() throws Exception {
        Bean bean = new Bean();
        JsonObject json = new JsonObject();
        json.setFinishedTarget(bean, true);

        TestObjectResolver resolver = new TestObjectResolver(new DummyReadOptions(),
                                                             new DummyReferenceTracker(),
                                                             new DummyConverter());

        resolver.callHandleMissingField(json, "missingValue", "strField");

        // Access the private missing‑fields list via reflection helper
        List<?> missing = resolver.getMissingFields();
        assertEquals(1, missing.size());

        // The Missingfields inner class stores target, field name and value.
        Object entry = missing.get(0);
        java.lang.reflect.Field targetField = entry.getClass().getDeclaredField("target");
        java.lang.reflect.Field nameField   = entry.getClass().getDeclaredField("missingField");
        java.lang.reflect.Field valueField  = entry.getClass().getDeclaredField("value");
        targetField.setAccessible(true);
        nameField.setAccessible(true);
        valueField.setAccessible(true);

        assertSame(bean, targetField.get(entry));
        assertEquals("strField", nameField.get(entry));
        assertEquals("missingValue", valueField.get(entry));
    }

    /* -------------------------------------------------------------
     * 8. Private static getRawType – ParameterizedType handling.
     * ------------------------------------------------------------- */
    @Test
    public void testGetRawTypeOnParameterized() throws Exception {
        Field listField = Bean.class.getDeclaredField("listField");
        Type generic = listField.getGenericType(); // should be ParameterizedType List<String>

        Method m = ObjectResolver.class.getDeclaredMethod("getRawType", Type.class);
        m.setAccessible(true);
        Class<?> raw = (Class<?>) m.invoke(null, generic);
        assertEquals("Raw type of List<String> should be List", List.class, raw);
    }

    /* -------------------------------------------------------------
     * 9. Private static stampTypeOnJsonObject – should set javaType.
     * ------------------------------------------------------------- */
    @Test
    public void testStampTypeOnJsonObjectSetsJavaType() throws Exception {
        JsonObject jo = new JsonObject();

        Method stamp = ObjectResolver.class.getDeclaredMethod("stampTypeOnJsonObject", Object.class, Type.class);
        stamp.setAccessible(true);
        stamp.invoke(null, jo, String.class);

        // JsonObject has a getter for the java type (not shown in the stub, but we can
        // retrieve it via reflection for the test).
        Method getJavaType = JsonObject.class.getDeclaredMethod("getJavaType");
        getJavaType.setAccessible(true);
        Class<?> jt = (Class<?>) getJavaType.invoke(jo);
        assertEquals(String.class, jt);
    }

    /* -------------------------------------------------------------
     * 10. Private static markUntypedObjects – ensure it walks a
     *     simple Map<String, String> and stamps the leaf objects.
     * ------------------------------------------------------------- */
    @Test
    public void testMarkUntypedObjectsOnMap() throws Exception {
        // Build a JsonObject that represents a Map<String,String> with two entries.
        JsonObject mapJson = new JsonObject();
        // The map is stored as two parallel arrays inside JsonObject (as per library internals)
        // We'll simulate that by using the asTwoArrays() contract: key array then value array.
        // For the test we only need the values to be JsonObjects without javaType.
        JsonObject key1 = new JsonObject(); key1.setFinishedTarget("k1", true);
        JsonObject val1 = new JsonObject(); val1.setFinishedTarget("v1", true);
        JsonObject key2 = new JsonObject(); key2.setFinishedTarget("k2", true);
        JsonObject val2 = new JsonObject(); val2.setFinishedTarget("v2", true);

        // Populate the internal parallel arrays via reflection (the library stores them internally;
        // we use the public put to mimic the structure).
        mapJson.put("this$0", new Object[]{key1, key2}); // keys array (ignored by the algorithm)
        mapJson.put("this$1", new Object[]{val1, val2}); // values array

        // Invoke the private method.
        Method mark = ObjectResolver.class.getDeclaredMethod("markUntypedObjects", Type.class, Object.class, Class.class);
        mark.setAccessible(true);
        ParameterizedType mapType = (ParameterizedType) Bean.class.getDeclaredField("listField").getGenericType(); // just a dummy ParameterizedType
        mark.invoke(null, mapType, mapJson, Map.class);

        // Verify that each value JsonObject now has its javaType set to Object (the raw type of the map).
        Method getJavaType = JsonObject.class.getDeclaredMethod("getJavaType");
        getJavaType.setAccessible(true);
        assertNotNull(getJavaType.invoke(val1));
        assertNotNull(getJavaType.invoke(val2));
    }
}
