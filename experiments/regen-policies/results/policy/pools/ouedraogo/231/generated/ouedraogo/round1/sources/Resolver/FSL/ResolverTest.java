package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class ResolverTest {

    /* ----------------------------------------------------------------------
     * Helper concrete implementation of the abstract Resolver class.
     * ---------------------------------------------------------------------- */
    private static class TestResolver extends Resolver {
        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        @Override
        public void traverseFields(final JsonObject jsonObj) {
            // No‑op for tests that do not need field traversal.
        }

        @Override
        protected Object readWithFactoryIfExists(final Object o, final Type compType) {
            return null; // No custom factory handling in these tests.
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // No‑op – collection handling is exercised via other methods.
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // No‑op – array handling is exercised via other methods.
        }

        @Override
        protected Object resolveArray(Type suggestedType, List<Object> list) {
            return null; // Not needed for current test scenarios.
        }
    }

    /* ----------------------------------------------------------------------
     * Minimal implementations of the library interfaces required by Resolver.
     * ---------------------------------------------------------------------- */
    private static class SimpleReadOptions implements ReadOptions {
        private final Map<String, Field> fields = new HashMap<>();
        private final Map<String, Injector> injectors = new HashMap<>();
        private final MissingFieldHandler missingFieldHandler;

        SimpleReadOptions(MissingFieldHandler handler) {
            this.missingFieldHandler = handler;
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
        @Override public MissingFieldHandler getMissingFieldHandler() { return missingFieldHandler; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return true; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return injectors; }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return fields; }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    private static class SimpleReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) {
            JsonObject o = map.get(id);
            if (o == null) throw new JsonIoException("Missing reference " + id);
            return o;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    private static class SimpleConverter implements Converter {
        @Override public boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target) {
            // Support primitive wrappers and String ↔ Number conversions.
            return (Number.class.isAssignableFrom(source) && Number.class.isAssignableFrom(target))
                    || source == String.class && target == String.class
                    || source == Integer.class && target == String.class
                    || source == String.class && target == Integer.class;
        }

        @Override public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
            return isSimpleTypeConversionSupported(source, target);
        }

        @Override public <T> T convert(Object source, Class<T> target) {
            if (source == null) return null;
            if (target == String.class) return target.cast(source.toString());
            if (target == Integer.class) {
                if (source instanceof Number) return target.cast(((Number) source).intValue());
                if (source instanceof String) return target.cast(Integer.valueOf((String) source));
            }
            if (target.isAssignableFrom(source.getClass())) {
                return target.cast(source);
            }
            throw new JsonIoException("Unsupported conversion");
        }

        // Unused methods from the real Converter interface are given default implementations.
        @Override public boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target, boolean ignore) { return isSimpleTypeConversionSupported(source, target); }
        @Override public boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target, boolean ignore, boolean ignore2) { return isSimpleTypeConversionSupported(source, target); }
        @Override public Object convert(Object source, Type targetType) { return source; }
        @Override public Object convert(Object source, Class<?> targetClass) { return convert(source, targetClass); }
    }

    /* ----------------------------------------------------------------------
     * Simple POJO used for field‑injection tests.
     * ---------------------------------------------------------------------- */
    public static class SimpleBean {
        public String name;
    }

    /* ----------------------------------------------------------------------
     * Test that the constructor correctly stores its collaborators.
     * ---------------------------------------------------------------------- */
    @Test
    public void testConstructorAndGetters() {
        SimpleReadOptions opts = new SimpleReadOptions(null);
        SimpleReferenceTracker refs = new SimpleReferenceTracker();
        SimpleConverter conv = new SimpleConverter();

        TestResolver r = new TestResolver(opts, refs, conv);
        assertSame(opts, r.getReadOptions());
        assertSame(refs, r.getReferences());
        assertSame(conv, r.getConverter());
        assertNotNull(r.getSealedSupplier());
    }

    /* ----------------------------------------------------------------------
     * Test push() and traverseJsonObject() – the stack should be emptied and
     * the visited map should contain the root object.
     * ---------------------------------------------------------------------- */
    @Test
    public void testPushAndTraverseJsonObject() {
        SimpleReadOptions opts = new SimpleReadOptions(null);
        SimpleReferenceTracker refs = new SimpleReferenceTracker();
        SimpleConverter conv = new SimpleConverter();

        TestResolver r = new TestResolver(opts, refs, conv);
        JsonObject root = new JsonObject();
        root.setFinished();               // mark as finished so traversal short‑circuits
        r.push(root);
        JsonObject result = r.traverseJsonObject(root);
        assertSame(root, result);
        // After traversal the internal stack must be empty.
        assertTrue(r.stack.isEmpty());
        // The root object must have been added to the visited map.
        assertTrue(r.visited.containsKey(root));
    }

    /* ----------------------------------------------------------------------
     * Verify that traverseMap() correctly records the map for later rehashing.
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseMapRecordsForRehash() {
        SimpleReadOptions opts = new SimpleReadOptions(null);
        SimpleReferenceTracker refs = new SimpleReferenceTracker();
        SimpleConverter conv = new SimpleConverter();

        TestResolver r = new TestResolver(opts, refs, conv);
        JsonObject mapObj = new JsonObject();
        mapObj.put("@type", "java.util.HashMap");
        mapObj.put("a", 1);
        mapObj.put("b", 2);
        // Simulate the internal representation: two parallel arrays.
        mapObj.setItems(new Object[]{new Object[]{"a","b"}, new Object[]{1,2}});
        // Mark as a map.
        mapObj.setMap(true);

        r.traverseMap(mapObj);
        // mapsToRehash should now contain the mapObj instance.
        assertTrue(r.mapsToRehash.contains(mapObj));
        // The map should be marked finished.
        assertTrue(mapObj.isFinished);
    }

    /* ----------------------------------------------------------------------
     * Test createInstance() for a type that has a pre‑registered factory
     * (ArrayList). The returned target should be an ArrayList and the JsonObject
     * should have its target set.
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateInstanceUsesDefaultInstantiator() {
        SimpleReadOptions opts = new SimpleReadOptions(null);
        SimpleReferenceTracker refs = new SimpleReferenceTracker();
        SimpleConverter conv = new SimpleConverter();

        TestResolver r = new TestResolver(opts, refs, conv);
        JsonObject jo = new JsonObject();
        jo.setRawType(ArrayList.class); // direct raw type
        Object instance = r.createInstance(jo);
        assertTrue(instance instanceof ArrayList);
        assertSame(instance, jo.getTarget());
    }

    /* ----------------------------------------------------------------------
     * Test createInstance() when the target is already set – the method must
     * return the existing instance without creating a new one.
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateInstanceReturnsExistingTarget() {
        SimpleReadOptions opts = new SimpleReadOptions(null);
        SimpleReferenceTracker refs = new SimpleReferenceTracker();
        SimpleConverter conv = new SimpleConverter();

        TestResolver r = new TestResolver(opts, refs, conv);
        JsonObject jo = new JsonObject();
        List<String> pre = new LinkedList<>();
        jo.setTarget(pre);
        Object instance = r.createInstance(jo);
        assertSame(pre, instance);
    }

    /* ----------------------------------------------------------------------
     * Test simple conversion path – a JsonObject holding a numeric value is
     * converted to Integer using the SimpleConverter.
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateInstanceSimpleConversion() {
        SimpleReadOptions opts = new SimpleReadOptions(null);
        SimpleReferenceTracker refs = new SimpleReferenceTracker();
        SimpleConverter conv = new SimpleConverter();

        TestResolver r = new TestResolver(opts, refs, conv);
        JsonObject jo = new JsonObject();
        jo.setRawType(Integer.class);
        jo.setValue("123"); // the JsonObject holds a String that can be converted to Integer
        Object instance = r.createInstance(jo);
        assertTrue(instance instanceof Integer);
        assertEquals(123, instance);
        assertTrue(jo.isFinished);
    }

    /* ----------------------------------------------------------------------
     * Verify that an array is created when the JsonObject contains items and
     * the target type is Object[]. The resulting array length must match the
     * number of items.
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateInstanceArrayCreation() {
        SimpleReadOptions opts = new SimpleReadOptions(null);
        SimpleReferenceTracker refs = new SimpleReferenceTracker();
        SimpleConverter conv = new SimpleConverter();

        TestResolver r = new TestResolver(opts, refs, conv);
        JsonObject jo = new JsonObject();
        jo.setRawType(Object[].class);
        jo.setItems(new Object[]{"x", "y", "z"});
        Object arr = r.createInstance(jo);
        assertTrue(arr.getClass().isArray());
        assertEquals(3, Array.getLength(arr));
        assertEquals("x", Array.get(arr, 0));
    }

    /* ----------------------------------------------------------------------
     * Test valueToTarget() for a primitive int[] – each element must be
     * converted using the SimpleConverter.
     * ---------------------------------------------------------------------- */
    @Test
    public void testValueToTargetPrimitiveArray() {
        SimpleReadOptions opts = new SimpleReadOptions(null);
        SimpleReferenceTracker refs = new SimpleReferenceTracker();
        SimpleConverter conv = new SimpleConverter();

        TestResolver r = new TestResolver(opts, refs, conv);
        JsonObject jo = new JsonObject();
        jo.setRawType(int[].class);
        jo.setItems(new Object[]{1, 2, 3});
        boolean handled = r.valueToTarget(jo);
        assertTrue(handled);
        assertTrue(jo.isFinished);
        int[] result = (int[]) jo.getTarget();
        assertArrayEquals(new int[]{1, 2, 3}, result);
    }

    /* ----------------------------------------------------------------------
     * Extensive tests for setArrayElement() covering all primitive array
     * types and the generic Object[] case, plus an illegal‑type scenario.
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetArrayElementAllSupportedTypes() {
        SimpleReadOptions opts = new SimpleReadOptions(null);
        SimpleReferenceTracker refs = new SimpleReferenceTracker();
        SimpleConverter conv = new SimpleConverter();

        TestResolver r = new TestResolver(opts, refs, conv);

        // Object[]
        Object[] objArr = new Object[2];
        r.setArrayElement(objArr, 0, "hello");
        assertEquals("hello", objArr[0]);

        // int[]
        int[] intArr = new int[2];
        r.setArrayElement(intArr, 1, 42);
        assertEquals(42, intArr[1]);

        // long[]
        long[] longArr = new long[1];
        r.setArrayElement(longArr, 0, 99L);
        assertEquals(99L, longArr[0]);

        // double[]
        double[] dblArr = new double[1];
        r.setArrayElement(dblArr, 0, 3.14);
        assertEquals(3.14, dblArr[0], 0.00001);

        // boolean[]
        boolean[] boolArr = new boolean[1];
        r.setArrayElement(boolArr, 0, true);
        assertTrue(boolArr[0]);

        // byte[]
        byte[] byteArr = new byte[1];
        r.setArrayElement(byteArr, 0, (byte) 7);
        assertEquals(7, byteArr[0]);

        // char[]
        char[] charArr = new char[1];
        r.setArrayElement(charArr, 0, 'Z');
        assertEquals('Z', charArr[0]);

        // short[]
        short[] shortArr = new short[1];
        r.setArrayElement(shortArr, 0, (short) 12);
        assertEquals(12, shortArr[0]);

        // float[]
        float[] floatArr = new float[1];
        r.setArrayElement(floatArr, 0, 2.5f);
        assertEquals(2.5f, floatArr[0], 0.00001f);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetArrayElementIllegalCombination() {
        SimpleReadOptions opts = new SimpleReadOptions(null);
        SimpleReferenceTracker refs = new SimpleReferenceTracker();
        SimpleConverter conv = new SimpleConverter();

        TestResolver r = new TestResolver(opts, refs, conv);
        // Attempt to store a String into an int[] – should throw.
        int[] intArr = new int[1];
        r.setArrayElement(intArr, 0, "not a number");
    }

    /* ----------------------------------------------------------------------
     * Verify that patchUnresolvedReferences() correctly injects a forward
     * reference into a bean field using the Injector mechanism.
     * ---------------------------------------------------------------------- */
    @Test
    public void testPatchUnresolvedReferencesFieldInjection() throws Exception {
        // Prepare a bean whose 'name' field will be injected.
        SimpleBean bean = new SimpleBean();

        // JsonObject that represents the bean (target = bean).
        JsonObject beanObj = new JsonObject();
        beanObj.setTarget(bean);

        // JsonObject that represents the referenced value (target = "patched").
        JsonObject refObj = new JsonObject();
        refObj.setTarget("patched");

        // Reference tracker must return the referenced object.
        SimpleReferenceTracker refs = new SimpleReferenceTracker();
        refs.put(42L, refObj);

        // Build a resolver with a MissingFieldHandler that does nothing.
        SimpleReadOptions opts = new SimpleReadOptions(null);
        SimpleConverter conv = new SimpleConverter();
        TestResolver r = new TestResolver(opts, refs, conv);

        // Register the field and an Injector for it.
        Field nameField = SimpleBean.class.getDeclaredField("name");
        Injector inj = Injector.create(nameField, "name");
        opts.getDeepDeclaredFields(SimpleBean.class).put("name", nameField);
        opts.getDeepInjectorMap(SimpleBean.class).put("name", inj);

        // Create the unresolved reference (field = "name", refId = 42).
        Resolver.UnresolvedReference unresolved = new Resolver.UnresolvedReference(beanObj, "name", 42L);
        r.unresolvedRefs.add(unresolved);

        // Trigger cleanup which internally calls patchUnresolvedReferences().
        r.cleanup();

        // The bean's field must now contain the injected value.
        assertEquals("patched", bean.name);
        // After cleanup the unresolved list must be empty.
        assertTrue(r.unresolvedRefs.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * Test that a MissingFieldHandler receives a callback for each missing
     * field recorded during resolution.
     * ---------------------------------------------------------------------- */
    @Test
    public void testHandleMissingFieldsInvokesHandler() {
        final List<String> calls = new ArrayList<>();
        MissingFieldHandler handler = (obj, fieldName, value) ->
                calls.add(obj + ":" + fieldName + "=" + value);

        SimpleReadOptions opts = new SimpleReadOptions(handler);
        SimpleReferenceTracker refs = new SimpleReferenceTracker();
        SimpleConverter conv = new SimpleConverter();

        TestResolver r = new TestResolver(opts, refs, conv);
        // Record a missing field.
        r.missingFields.add(new Resolver.Missingfields("targetObj", "missingField", 99));

        // Invoke cleanup which triggers handleMissingFields().
        r.cleanup();

        assertEquals(1, calls.size());
        assertEquals("targetObj:missingField=99", calls.get(0));
    }

    /* ----------------------------------------------------------------------
     * Ensure that cleanup() clears internal collections and seals the
     * SealedSupplier.
     * ---------------------------------------------------------------------- */
    @Test
    public void testCleanupResetsState() {
        SimpleReadOptions opts = new SimpleReadOptions(null);
        SimpleReferenceTracker refs = new SimpleReferenceTracker();
        SimpleConverter conv = new SimpleConverter();

        TestResolver r = new TestResolver(opts, refs, conv);
        // Populate a few internal structures.
        r.stack.push(new JsonObject());
        r.unresolvedRefs.add(new Resolver.UnresolvedReference(new JsonObject(), "field", 1L));
        r.mapsToRehash.add(new JsonObject());
        r.missingFields.add(new Resolver.Missingfields("obj", "fld", "val"));

        // Perform cleanup.
        r.cleanup();

        assertTrue(r.stack.isEmpty());
        assertTrue(r.unresolvedRefs.isEmpty());
        assertTrue(r.mapsToRehash.isEmpty());
        assertTrue(r.missingFields.isEmpty());
        assertNull(r.references);
        assertNull(r.readOptions);
        // The sealed supplier must be sealed – calling get() returns true.
        assertTrue(r.getSealedSupplier().get());
    }
}
