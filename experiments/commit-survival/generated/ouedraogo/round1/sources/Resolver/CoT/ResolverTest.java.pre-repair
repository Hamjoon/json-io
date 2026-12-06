package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver.UnresolvedReference;
import com.cedarsoftware.io.Resolver.Missingfields;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ResolverTest {

    /* --------------------------------------------------------------
     * Helper concrete implementation of the abstract Resolver class.
     * All abstract methods are given minimal, no‑op behaviour that
     * is sufficient for exercising the non‑abstract logic of Resolver.
     * -------------------------------------------------------------- */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        @Override
        public void traverseFields(final JsonObject jsonObj) {
            // No fields to traverse in our tests.
        }

        @Override
        protected Object readWithFactoryIfExists(final Object o, final Class<?> compType) {
            // No factories used in our tests.
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // Collections are not needed for the current test suite.
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // Arrays are not needed for the current test suite.
        }

        @Override
        public void assignField(final JsonObject jsonObj, final Injector injector, final Object rhs) {
            // No field assignment needed for the current test suite.
        }
    }

    /* --------------------------------------------------------------
     * Very small stub implementations of the library interfaces.
     * They provide deterministic behaviour without pulling in the
     * full library implementation.
     * -------------------------------------------------------------- */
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
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return Collections.emptyMap(); }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(JsonObject jObj) { return null; }
        @Override public JsonObject get(Long l) { return map.get(l); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Very small Converter that only supports identity conversion
     *  and primitive wrapper conversion.  It implements the two
     *  methods that Resolver uses. */
    private static class StubConverter extends Converter {
        @Override
        public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
            // Support conversion when target is assignable from source
            return target.isAssignableFrom(source);
        }

        @Override
        public Object convert(Object source, Class<?> target) {
            // Simple identity conversion – throw if not assignable
            if (source == null) {
                return null;
            }
            if (!target.isAssignableFrom(source.getClass())) {
                // attempt primitive wrapper conversion for common cases
                if (target == int.class && source instanceof Number) {
                    return ((Number) source).intValue();
                }
                if (target == long.class && source instanceof Number) {
                    return ((Number) source).longValue();
                }
                if (target == double.class && source instanceof Number) {
                    return ((Number) source).doubleValue();
                }
                if (target == boolean.class && source instanceof Boolean) {
                    return source;
                }
                throw new IllegalArgumentException("Cannot convert " + source.getClass() + " to " + target);
            }
            return source;
        }
    }

    private TestResolver resolver;
    private StubReadOptions readOptions;
    private StubReferenceTracker referenceTracker;
    private StubConverter converter;

    @Before
    public void setUp() {
        readOptions = new StubReadOptions();
        referenceTracker = new StubReferenceTracker();
        converter = new StubConverter();
        resolver = new TestResolver(readOptions, referenceTracker, converter);
    }

    /* --------------------------------------------------------------
     * 1. List of public methods (extracted from Resolver)
     * --------------------------------------------------------------
     * public ReadOptions getReadOptions()
     * public ReferenceTracker getReferences()
     * public Converter getConverter()
     * public <T> T toJavaObjects(JsonObject rootObj, Class<T> root)
     * public <T> T traverseJsonObject(JsonObject root)
     * public void traverseSpecificType(JsonObject jsonObj)
     * public SealedSupplier getSealedSupplier()
     * public void push(JsonObject jsonObject)
     * public boolean valueToTarget(JsonObject jsonObject)
     * public boolean isConvertable(Class<?> type)
     * public Object createJavaFromJson(Object root)
     */

    /* --------------------------------------------------------------
     * 2. Basic test for each public method
     * -------------------------------------------------------------- */

    @Test
    public void testGetReadOptions() {
        assertSame(readOptions, resolver.getReadOptions());
    }

    @Test
    public void testGetReferences() {
        assertSame(referenceTracker, resolver.getReferences());
    }

    @Test
    public void testGetConverter() {
        assertSame(converter, resolver.getConverter());
    }

    @Test
    public void testToJavaObjects_NullRoot() {
        assertNull(resolver.toJavaObjects(null, Object.class));
    }

    @Test
    public void testTraverseJsonObject_EmptyObject() {
        JsonObject empty = new JsonObject();
        // No keys, not finished – should simply return null target
        Object result = resolver.traverseJsonObject(empty);
        assertNull(result);
        assertNull(empty.getTarget());
    }

    @Test
    public void testTraverseSpecificType_Array() {
        JsonObject arr = new JsonObject();
        arr.put(JsonObject.ITEMS, new Object[]{1, 2, 3});
        arr.put(JsonObject.KEYS, null); // not a map
        arr.setJsonArray(new Object[]{1, 2, 3});
        arr.setJavaType(int[].class);
        // Mark as array
        arr.put("@type", "java.util.ArrayList"); // not used, just to avoid null pointer
        // Force isArray() true via internal flag – we rely on JsonObject implementation
        // Since we cannot change internal flags, we call the public method that will treat it as array
        // The abstract traverseArray does nothing, we only verify that no exception is thrown.
        resolver.traverseSpecificType(arr);
        // No side‑effects to check; the test passes if no exception is thrown.
    }

    @Test
    public void testGetSealedSupplier() {
        SealedSupplier supplier = resolver.getSealedSupplier();
        assertNotNull(supplier);
        // The supplier initially returns null (unsealed state)
        assertNull(supplier.get());
    }

    @Test
    public void testPushAndStackBehaviour() {
        JsonObject obj = new JsonObject();
        resolver.push(obj);
        // The internal stack is package‑private, but we can indirectly test
        // that traverseJsonObject will pop the object we just pushed.
        JsonObject root = new JsonObject();
        resolver.push(root);
        resolver.traverseJsonObject(root); // should finish without error
        assertNull(root.getTarget()); // still null because we did not create an instance
    }

    @Test
    public void testIsConvertable_KnownAndUnknown() {
        assertTrue(resolver.isConvertable(Integer.class)); // "java.lang.Integer" is in the set
        assertFalse(resolver.isConvertable(List.class));   // List is not listed
    }

    @Test
    public void testCreateJavaFromJson_ArrayWrapping() {
        Object[] array = new Object[]{"a", "b"};
        Object result = resolver.createJavaFromJson(array);
        assertSame(array, result);
    }

    @Test
    public void testCreateJavaFromJson_JsonObjectWrapping() {
        JsonObject jo = new JsonObject();
        jo.put("x", 1);
        Object result = resolver.createJavaFromJson(jo);
        // The returned object is the instance created by createInstance – for an empty JsonObject it will be a Map‑like JsonObject
        // Since our StubReadOptions returns isReturningJavaObjects() == true, a new JsonObject (Map) is created.
        assertNotNull(result);
        assertTrue(result instanceof JsonObject);
    }

    @Test
    public void testCreateJavaFromJson_PrimitivePassThrough() {
        String s = "plain string";
        assertSame(s, resolver.createJavaFromJson(s));
    }

    /* --------------------------------------------------------------
     * 3. Edge cases & exception handling
     * -------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void testTraverseMap_UnbalancedKeysAndItems_Throws() {
        JsonObject mapObj = new JsonObject();
        // keys array length 2, items array length 1 -> should trigger exception
        mapObj.put(JsonObject.KEYS, new Object[]{"k1", "k2"});
        mapObj.put(JsonObject.ITEMS, new Object[]{"v1"});
        // invoke the private method via reflection because it is protected
        try {
            java.lang.reflect.Method m = Resolver.class.getDeclaredMethod("traverseMap", JsonObject.class);
            m.setAccessible(true);
            m.invoke(resolver, mapObj);
            fail("Expected JsonIoException due to unbalanced map");
        } catch (java.lang.reflect.InvocationTargetException e) {
            // unwrap and rethrow the cause
            throw (JsonIoException) e.getCause();
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    @Test
    public void testValueToTarget_ConvertableArray() {
        JsonObject json = new JsonObject();
        json.javaType = int[].class; // directly set the field for test purposes
        json.setJsonArray(new Object[]{1, 2, 3});
        boolean converted = resolver.valueToTarget(json);
        assertTrue(converted);
        Object target = json.getTarget();
        assertTrue(target instanceof int[]);
        assertArrayEquals(new int[]{1, 2, 3}, (int[]) target);
    }

    @Test
    public void testValueToTarget_NonConvertableReturnsFalse() {
        JsonObject json = new JsonObject();
        json.javaType = List.class; // List is not in convertableValues
        json.setValue(Arrays.asList("a", "b"));
        boolean result = resolver.valueToTarget(json);
        assertFalse(result);
        assertNull(json.getTarget());
    }

    @Test
    public void testValueToTarget_WithHintType() {
        JsonObject json = new JsonObject();
        json.javaType = null; // force using hint
        json.hintType = String.class;
        json.setValue("hello");
        // Converter can convert a String to String, so conversion should succeed
        boolean ok = resolver.valueToTarget(json);
        assertTrue(ok);
        assertEquals("hello", json.getTarget());
    }

    @Test(expected = JsonIoException.class)
    public void testPatchUnresolvedReferences_WithMissingFieldThrows() throws Exception {
        // Setup an UnresolvedReference that points to a non‑existent field.
        JsonObject referencing = new JsonObject();
        referencing.setTarget(new Object()); // dummy target
        UnresolvedReference ref = new UnresolvedReference(referencing, "nonexistent", 999L);
        // Add reference to resolver's private list via reflection
        java.lang.reflect.Field listField = Resolver.class.getDeclaredField("unresolvedRefs");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<UnresolvedReference> list = (Collection<UnresolvedReference>) listField.get(resolver);
        list.add(ref);
        // Also add a dummy reference entry so that references.get returns a JsonObject
        JsonObject dummy = new JsonObject();
        dummy.setTarget("dummy");
        referenceTracker.put(999L, dummy);
        // Invoke the private patchUnresolvedReferences method
        java.lang.reflect.Method m = Resolver.class.getDeclaredMethod("patchUnresolvedReferences");
        m.setAccessible(true);
        try {
            m.invoke(resolver);
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw (JsonIoException) e.getCause();
        }
    }

    /* --------------------------------------------------------------
     * 4. Comprehensive test that runs a small realistic flow:
     *    - create a JsonObject representing a simple POJO with a
     *      primitive field,
     *    - run toJavaObjects,
     *    - verify the created instance has the expected field value.
     * -------------------------------------------------------------- */
    public static class SimpleBean {
        public int id;
    }

    @Test
    public void testToJavaObjects_CreatesSimpleBean() {
        // Build a JsonObject that mimics {"@type":"com.cedarsoftware.io.ResolverTest$SimpleBean","id":42}
        JsonObject beanJson = new JsonObject();
        beanJson.put("@type", SimpleBean.class.getName());
        beanJson.put("id", 42);
        // Hint type is SimpleBean.class so Resolver knows what to create
        beanJson.hintType = SimpleBean.class;

        SimpleBean result = resolver.toJavaObjects(beanJson, SimpleBean.class);
        assertNotNull(result);
        assertEquals(42, result.id);
    }
}
