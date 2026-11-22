package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class MapResolverTest {

    /* ----------------------------------------------------------------------
     * Minimal stub implementations required for the tests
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
        @Override public ClassLoader getClassLoader() { return null; }
        @Override public boolean isFailOnUnknownType() { return false; }
        @Override public Class<?> getUnknownTypeClass() { return null; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getMaxDepth() { return 0; }
        @Override public int getLruSize() { return 0; }
        @Override public String getTypeNameAlias(String typeName) { return null; }
        @Override public boolean isClassCoerced(String className) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return null; }
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return false; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) {
            return injectorMap;
        }
        @Override public void clearCaches() {}
        @Override public Map<String, java.lang.reflect.Field> getDeepDeclaredFields(Class<?> c) { return null; }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(JsonObject jObj) { return null; }
        @Override public JsonObject get(Long jObj) { return map.get(jObj); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /* ----------------------------------------------------------------------
     * Test helper – a concrete subclass that lets us observe push()
     * ---------------------------------------------------------------------- */
    private static class TestMapResolver extends MapResolver {
        final List<JsonObject> pushed = new ArrayList<>();

        TestMapResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override
        public void push(JsonObject jsonObject) {
            pushed.add(jsonObject);
        }

        // expose protected methods for the test
        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return super.readWithFactoryIfExists(o, compType);
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            super.traverseCollection(jsonObj);
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            super.assignField(jsonObj, injector, rhs);
        }
    }

    /* ----------------------------------------------------------------------
     * Sample bean used for injector creation
     * ---------------------------------------------------------------------- */
    public static class SampleBean {
        public int intField;
        public String strField;
        public Integer nullableInt;
    }

    /* ----------------------------------------------------------------------
     * 1. traverseFields – null RHS handling
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseFields_NullRhs() {
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("a", null);
        jsonObj.put("b", "value");

        TestMapResolver resolver = new TestMapResolver(new StubReadOptions(Collections.emptyMap()),
                new StubReferenceTracker(),
                new Converter());

        resolver.traverseFields(jsonObj);

        assertTrue(jsonObj.containsKey("a"));
        assertNull(jsonObj.get("a"));
        assertEquals("value", jsonObj.get("b"));
        assertNull(jsonObj.getTarget()); // target should be cleared
    }

    /* ----------------------------------------------------------------------
     * 2. traverseFields – array RHS handling (push should receive a JsonObject wrapping the array)
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseFields_ArrayRhs() {
        Object[] arr = new Object[] { "one", "two" };
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("arr", arr);

        TestMapResolver resolver = new TestMapResolver(new StubReadOptions(Collections.emptyMap()),
                new StubReferenceTracker(),
                new Converter());

        resolver.traverseFields(jsonObj);

        // The original array must stay unchanged
        assertSame(arr, jsonObj.get("arr"));
        // A JsonObject representing the array should have been pushed
        assertEquals(1, resolver.pushed.size());
        JsonObject pushed = resolver.pushed.get(0);
        assertArrayEquals(arr, pushed.getJsonArray());
    }

    /* ----------------------------------------------------------------------
     * 3. traverseFields – primitive conversion via injector
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseFields_PrimitiveConversion() throws Exception {
        // Prepare injector for the field "intField" (type int)
        Field intField = SampleBean.class.getField("intField");
        Injector intInjector = Injector.create(intField, "intField");

        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("intField", intInjector);

        JsonObject jsonObj = new JsonObject();
        jsonObj.put("intField", 42L); // JSON would give us a Long

        TestMapResolver resolver = new TestMapResolver(new StubReadOptions(injectorMap),
                new StubReferenceTracker(),
                new Converter());

        resolver.traverseFields(jsonObj);

        Object result = jsonObj.get("intField");
        // The Converter should have turned the Long into an Integer (or int boxed)
        assertTrue(result instanceof Integer);
        assertEquals(42, result);
    }

    /* ----------------------------------------------------------------------
     * 4. traverseFields – empty string to null for non‑String target type
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseFields_EmptyStringBecomesNull() throws Exception {
        Field nullableIntField = SampleBean.class.getField("nullableInt");
        Injector inj = Injector.create(nullableIntField, "nullableInt");

        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("nullableInt", inj);

        JsonObject jsonObj = new JsonObject();
        jsonObj.put("nullableInt", "   "); // empty after trim

        TestMapResolver resolver = new TestMapResolver(new StubReadOptions(injectorMap),
                new StubReferenceTracker(),
                new Converter());

        resolver.traverseFields(jsonObj);

        assertNull(jsonObj.get("nullableInt"));
    }

    /* ----------------------------------------------------------------------
     * 5. traverseFields – non‑referenceable class handling (value conversion inside JsonObject)
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseFields_NonReferenceableClassConversion() throws Exception {
        // Create a dummy class and make the ReadOptions claim it is non‑referenceable
        class NonRefClass { public String value; }

        Field dummyField = NonRefClass.class.getDeclaredField("value");
        Injector inj = Injector.create(dummyField, "value");

        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("nonRef", inj);

        // Stub ReadOptions that reports NonRefClass as non‑referenceable
        ReadOptions ro = new StubReadOptions(injectorMap) {
            @Override public boolean isNonReferenceableClass(Class<?> clazz) {
                return NonRefClass.class.equals(clazz);
            }
        };

        // JsonObject representing the field value
        JsonObject inner = new JsonObject();
        inner.setValue("123"); // raw string

        JsonObject jsonObj = new JsonObject();
        jsonObj.put("nonRef", inner); // map entry points to the JsonObject

        TestMapResolver resolver = new TestMapResolver(ro, new StubReferenceTracker(), new Converter());

        resolver.traverseFields(jsonObj);

        // The same JsonObject should stay in the map, but its internal value
        // must have been converted to the target type (String -> String, no change)
        Object stored = jsonObj.get("nonRef");
        assertSame(inner, stored);
        assertEquals("123", inner.getValue());
    }

    /* ----------------------------------------------------------------------
     * 6. traverseFields – reference resolution via @ref
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseFields_ReferenceResolution() {
        // Create the referenced object with @id = 100
        JsonObject referenced = new JsonObject();
        referenced.put("@id", 100L);
        referenced.put("name", "refTarget");

        // Register it in the ReferenceTracker
        StubReferenceTracker tracker = new StubReferenceTracker();
        tracker.put(100L, referenced);

        // JsonObject that contains a field referencing the above object via @ref
        JsonObject jsonObj = new JsonObject();
        JsonObject refHolder = new JsonObject();
        refHolder.put("@ref", 100L);
        jsonObj.put("myRef", refHolder);

        TestMapResolver resolver = new TestMapResolver(new StubReadOptions(Collections.emptyMap()),
                tracker,
                new Converter());

        resolver.traverseFields(jsonObj);

        // After traversal the field should point directly to the referenced JsonObject
        Object result = jsonObj.get("myRef");
        assertSame(referenced, result);
    }

    /* ----------------------------------------------------------------------
     * 7. traverseCollection – handling of plain objects, arrays and references
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseCollection_MixedElements() {
        // Prepare a collection JsonObject (it represents a List)
        JsonObject collection = new JsonObject();

        JsonObject plainObj = new JsonObject();
        plainObj.put("plain", "value");

        // An array element inside the collection
        Object[] innerArray = new Object[] { "a", "b" };
        JsonObject arrayWrapper = new JsonObject();
        arrayWrapper.setJsonArray(innerArray);

        // A referenced element
        JsonObject referenced = new JsonObject();
        referenced.put("@id", 200L);
        referenced.put("refField", "refVal");
        StubReferenceTracker tracker = new StubReferenceTracker();
        tracker.put(200L, referenced);

        JsonObject refHolder = new JsonObject();
        refHolder.put("@ref", 200L);

        // Assemble the json array for the collection
        JsonObject[] items = new JsonObject[] { plainObj, arrayWrapper, refHolder };
        collection.setJsonArray(items);

        TestMapResolver resolver = new TestMapResolver(new StubReadOptions(Collections.emptyMap()),
                tracker,
                new Converter());

        resolver.traverseCollection(collection);

        // Verify that the array wrapper was pushed (because it is an array inside collection)
        assertEquals(1, resolver.pushed.size());
        JsonObject pushedArray = resolver.pushed.get(0);
        assertArrayEquals(innerArray, pushedArray.getJsonArray());

        // Verify reference resolution – the third element should now be the referenced JsonObject
        Object[] resultArray = collection.getJsonArray();
        assertSame(referenced, resultArray[2]);

        // The first element should stay unchanged (plain object)
        assertSame(plainObj, resultArray[0]);
    }

    /* ----------------------------------------------------------------------
     * 8. traverseArray – simply forwards to traverseCollection (behaviour already covered)
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseArray_DelegatesToTraverseCollection() {
        // Build a JsonObject that mimics an array with a single primitive element
        JsonObject arrayObj = new JsonObject();
        arrayObj.setJsonArray(new Object[] { "elem" });

        TestMapResolver resolver = new TestMapResolver(new StubReadOptions(Collections.emptyMap()),
                new StubReferenceTracker(),
                new Converter());

        resolver.traverseArray(arrayObj);

        // No exception means the delegation succeeded; verify that the array content is unchanged
        assertArrayEquals(new Object[] { "elem" }, arrayObj.getJsonArray());
    }

    /* ----------------------------------------------------------------------
     * 9. readWithFactoryIfExists – always returns null
     * ---------------------------------------------------------------------- */
    @Test
    public void testReadWithFactoryIfExists_ReturnsNull() {
        TestMapResolver resolver = new TestMapResolver(new StubReadOptions(Collections.emptyMap()),
                new StubReferenceTracker(),
                new Converter());

        assertNull(resolver.readWithFactoryIfExists(new Object(), Object.class));
    }

    /* ----------------------------------------------------------------------
     * 10. assignField – method is empty (no exception)
     * ---------------------------------------------------------------------- */
    @Test
    public void testAssignField_DoesNothing() throws Exception {
        TestMapResolver resolver = new TestMapResolver(new StubReadOptions(Collections.emptyMap()),
                new StubReferenceTracker(),
                new Converter());

        JsonObject dummy = new JsonObject();
        Field f = SampleBean.class.getField("intField");
        Injector inj = Injector.create(f, "intField");
        resolver.assignField(dummy, inj, 123);
        // No assertion needed – the test passes if no exception is thrown
    }
}
