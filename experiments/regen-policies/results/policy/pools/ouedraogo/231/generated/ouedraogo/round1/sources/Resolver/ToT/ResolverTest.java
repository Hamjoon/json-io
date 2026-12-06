package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver.UnresolvedReference;
import com.cedarsoftware.io.Resolver.Missingfields;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.function.Function;

import static org.junit.Assert.*;

public class ResolverTest {

    /* ------------------------------------------------------------------------
     *  Helper concrete implementation of the abstract Resolver class.
     * ------------------------------------------------------------------------ */
    private static class TestResolver extends Resolver {
        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        /* The abstract methods are implemented with the simplest possible
         * behaviour that still allows the public methods of Resolver to be
         * exercised. */
        @Override
        public void traverseFields(JsonObject jsonObj) {
            // No fields – this is a “plain” object for the tests.
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Type compType) {
            return null; // No special factories used in the tests.
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // Simulate a collection by creating an empty ArrayList and marking
            // the JsonObject as finished.
            jsonObj.setTarget(new ArrayList<>());
            jsonObj.setFinished();
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // Simulate an array by creating an Object[] of the appropriate length.
            Object[] items = jsonObj.getItems();
            int len = (items == null) ? 0 : items.length;
            jsonObj.setTarget(Array.newInstance(Object.class, len));
            jsonObj.setFinished();
        }

        /* --------------------------------------------------------------------
         *  Expose some protected members for the test suite.
         * -------------------------------------------------------------------- */
        void addUnresolvedReference(UnresolvedReference ref) {
            unresolvedRefs.add(ref);
        }

        void addMapToRehash(JsonObject obj) {
            mapsToRehash.add(obj);
        }

        Collection<UnresolvedReference> getUnresolvedRefs() {
            return unresolvedRefs;
        }

        Collection<JsonObject> getMapsToRehash() {
            return mapsToRehash;
        }

        // expose setArrayElement for direct testing
        public void publicSetArrayElement(Object array, int index, Object element) {
            setArrayElement(array, index, element);
        }

        // expose cleanup for verification
        public void publicCleanup() {
            cleanup();
        }
    }

    /* ------------------------------------------------------------------------
     *  Very small stub implementations of the library interfaces.
     * ------------------------------------------------------------------------ */
    private static class StubReadOptions implements ReadOptions {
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
        @Override public MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public ClassFactory getClassFactory(Class<?> c) { return null; }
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
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) {
            JsonObject jo = map.get(id);
            if (jo == null) throw new IllegalStateException("Missing reference " + id);
            return jo;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    private static class StubConverter implements Converter {
        @Override public boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target) {
            // Simple support for Integer, String and primitive wrappers
            return (source == String.class && (target == Integer.class || target == int.class))
                    || (source == Number.class && (target == String.class));
        }

        @Override public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
            return isSimpleTypeConversionSupported(source, target);
        }

        @Override public <T> T convert(Object source, Class<T> target) {
            if (source == null) return null;
            if (target == Integer.class || target == int.class) {
                if (source instanceof String) {
                    return target.cast(Integer.valueOf((String) source));
                } else if (source instanceof Number) {
                    return target.cast(((Number) source).intValue());
                }
            }
            if (target == String.class) {
                return target.cast(source.toString());
            }
            // fallback – just cast
            return target.cast(source);
        }

        // The remaining methods of the Converter interface are irrelevant for the tests
        @Override public Object convert(Object source, Type target) { return convert(source, (Class<?>) target); }
        @Override public Object convert(Object source, Class<?> target, Object defaultValue) { return convert(source, target); }
    }

    /* ------------------------------------------------------------------------
     *  Helper to create a JsonObject with a simple value.
     * ------------------------------------------------------------------------ */
    private JsonObject makeValueObject(Object value) {
        JsonObject jo = new JsonObject();
        jo.setValue(value);
        return jo;
    }

    /* ------------------------------------------------------------------------
     *  Test 1 – Verify getters return the same instances provided to the ctor.
     * ------------------------------------------------------------------------ */
    @Test
    public void testGetters() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        assertSame(ro, resolver.getReadOptions());
        assertSame(rt, resolver.getReferences());
        assertSame(cv, resolver.getConverter());
    }

    /* ------------------------------------------------------------------------
     *  Test 2 – toJavaObjects returns null when the root JsonObject is null.
     * ------------------------------------------------------------------------ */
    @Test
    public void testToJavaObjects_NullRoot() {
        TestResolver resolver = new TestResolver(new StubReadOptions(),
                                                new StubReferenceTracker(),
                                                new StubConverter());
        assertNull(resolver.toJavaObjects(null, null));
    }

    /* ------------------------------------------------------------------------
     *  Test 3 – toJavaObjects resolves a forward reference.
     * ------------------------------------------------------------------------ */
    @Test
    public void testToJavaObjects_ReferenceResolution() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        // The target object that will be referenced.
        JsonObject target = new JsonObject();
        target.setValue("referenced");
        // Mark it as finished so that getTarget() returns the value.
        target.setFinished();

        // Put it into the reference tracker with id 42.
        rt.put(42L, target);

        // Create a JsonObject that only contains a @ref to id 42.
        JsonObject ref = new JsonObject();
        ref.put("@ref", 42L); // JsonObject treats presence of "@ref" as a reference.
        // The resolver will see isReference() == true.

        TestResolver resolver = new TestResolver(ro, rt, cv);
        Object result = resolver.toJavaObjects(ref, null);
        // The resolved object should be the same as the target's value.
        assertEquals("referenced", result);
    }

    /* ------------------------------------------------------------------------
     *  Test 4 – push adds an object to the internal stack and traverseJsonObject
     *           processes it.
     * ------------------------------------------------------------------------ */
    @Test
    public void testPushAndTraverseJsonObject() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        JsonObject root = new JsonObject(); // simple empty object

        TestResolver resolver = new TestResolver(ro, rt, cv);
        resolver.push(root);
        resolver.traverseJsonObject(root);
        // After traversal, the root should have a non‑null target (ArrayList from traverseCollection)
        assertNotNull(root.getTarget());
        assertTrue(root.getTarget() instanceof ArrayList);
    }

    /* ------------------------------------------------------------------------
     *  Test 5 – setArrayElement correctly stores values into Object[] and primitive arrays.
     * ------------------------------------------------------------------------ */
    @Test
    public void testSetArrayElement_ObjectArray() {
        TestResolver resolver = new TestResolver(new StubReadOptions(),
                                                new StubReferenceTracker(),
                                                new StubConverter());

        String[] arr = new String[3];
        resolver.publicSetArrayElement(arr, 1, "hello");
        assertEquals("hello", arr[1]);
    }

    @Test
    public void testSetArrayElement_PrimitiveIntArray() {
        TestResolver resolver = new TestResolver(new StubReadOptions(),
                                                new StubReferenceTracker(),
                                                new StubConverter());

        int[] arr = new int[2];
        resolver.publicSetArrayElement(arr, 0, 42);
        resolver.publicSetArrayElement(arr, 1, null); // null should become 0
        assertArrayEquals(new int[]{42, 0}, arr);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetArrayElement_TypeMismatch() {
        TestResolver resolver = new TestResolver(new StubReadOptions(),
                                                new StubReferenceTracker(),
                                                new StubConverter());

        int[] arr = new int[1];
        // Trying to store a String into an int[] should throw.
        resolver.publicSetArrayElement(arr, 0, "not a number");
    }

    /* ------------------------------------------------------------------------
     *  Test 6 – valueToTarget converts simple scalar values using the Converter.
     * ------------------------------------------------------------------------ */
    @Test
    public void testValueToTarget_SimpleConversion() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        JsonObject jo = new JsonObject();
        jo.setValue("123"); // raw JSON string representing a number
        // Simulate that the JsonObject knows it should become an Integer
        jo.put("@type", "java.lang.Integer");

        TestResolver resolver = new TestResolver(ro, rt, cv);
        boolean converted = resolver.valueToTarget(jo);
        assertTrue(converted);
        assertEquals(123, jo.getTarget()); // target should be an Integer
    }

    /* ------------------------------------------------------------------------
     *  Test 7 – valueToTarget handles array conversion.
     * ------------------------------------------------------------------------ */
    @Test
    public void testValueToTarget_ArrayConversion() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        JsonObject arrayObj = new JsonObject();
        // Simulate JSON array ["1","2","3"]
        arrayObj.setItems(new Object[]{"1", "2", "3"});
        // Declare that the expected Java type is int[]
        arrayObj.put("@type", "int[]");

        TestResolver resolver = new TestResolver(ro, rt, cv);
        boolean converted = resolver.valueToTarget(arrayObj);
        assertTrue(converted);
        assertTrue(arrayObj.getTarget() instanceof int[]);
        int[] result = (int[]) arrayObj.getTarget();
        assertArrayEquals(new int[]{1, 2, 3}, result);
    }

    /* ------------------------------------------------------------------------
     *  Test 8 – cleanup clears internal collections and seals the supplier.
     * ------------------------------------------------------------------------ */
    @Test
    public void testCleanupClearsStateAndSealsSupplier() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        // Populate collections that cleanup is supposed to empty.
        resolver.addUnresolvedReference(new UnresolvedReference(new JsonObject(), "field", 1L));
        resolver.addMapToRehash(new JsonObject());

        // Verify collections are non‑empty before cleanup.
        assertFalse(resolver.getUnresolvedRefs().isEmpty());
        assertFalse(resolver.getMapsToRehash().isEmpty());

        // Capture the sealed supplier before cleanup.
        SealedSupplier supplier = resolver.getSealedSupplier();
        assertNotNull(supplier);
        assertFalse(supplier.get());

        // Perform cleanup.
        resolver.publicCleanup();

        // After cleanup the internal collections must be empty.
        assertTrue(resolver.getUnresolvedRefs().isEmpty());
        assertTrue(resolver.getMapsToRehash().isEmpty());

        // The sealed supplier should now be sealed (returns true).
        assertTrue(supplier.get());
    }

    /* ------------------------------------------------------------------------
     *  Test 9 – getSealedSupplier returns a functional supplier.
     * ------------------------------------------------------------------------ */
    @Test
    public void testGetSealedSupplier() {
        TestResolver resolver = new TestResolver(new StubReadOptions(),
                                                new StubReferenceTracker(),
                                                new StubConverter());
        SealedSupplier supplier = resolver.getSealedSupplier();
        assertNotNull(supplier);
        // Initially not sealed.
        assertFalse(supplier.get());
        // Seal it manually and verify.
        supplier.seal();
        assertTrue(supplier.get());
    }

    /* ------------------------------------------------------------------------
     *  Test 10 – traverseSpecificType delegates to the appropriate method.
     * ------------------------------------------------------------------------ */
    @Test
    public void testTraverseSpecificTypeDelegation() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        // Array case
        JsonObject arr = new JsonObject();
        arr.setItems(new Object[]{1, 2});
        resolver.traverseSpecificType(arr);
        assertNotNull(arr.getTarget()); // set by traverseArray

        // Collection case
        JsonObject coll = new JsonObject();
        coll.put("@type", "java.util.ArrayList");
        resolver.traverseSpecificType(coll);
        assertTrue(coll.getTarget() instanceof ArrayList);

        // Map case
        JsonObject map = new JsonObject();
        map.put("@type", "java.util.HashMap");
        // Populate map with two parallel arrays for keys and values.
        map.put("@keys", new Object[]{"k"});
        map.put("@items", new Object[]{"v"});
        resolver.traverseSpecificType(map);
        // The map will be added to mapsToRehash for later processing.
        assertTrue(resolver.getMapsToRehash().contains(map));
    }
}
