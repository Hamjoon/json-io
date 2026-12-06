package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class ResolverTest {

    /* -------------------------------------------------------------
     *  Helper concrete Resolver implementation used for testing.
     * ------------------------------------------------------------- */
    private static class TestResolver extends Resolver {
        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        @Override
        public void traverseFields(final JsonObject jsonObj) {
            // simple implementation: just create a plain HashMap as the target
            jsonObj.setTarget(new HashMap<>());
            jsonObj.setFinished();
        }

        @Override
        protected Object readWithFactoryIfExists(final Object o, final Type compType) {
            return null; // no factory used in the tests
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // create an empty ArrayList and mark as finished
            jsonObj.setTarget(new ArrayList<>());
            jsonObj.setFinished();
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // create an empty Object[] and mark as finished
            jsonObj.setTarget(new Object[0]);
            jsonObj.setFinished();
        }

        @Override
        protected Object resolveArray(Type suggestedType, List<Object> list) {
            return null; // not needed for current tests
        }
    }

    /* -------------------------------------------------------------
     *  Simple ReadOptions implementation – returns sensible defaults.
     * ------------------------------------------------------------- */
    private static class SimpleReadOptions implements ReadOptions {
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

    /* -------------------------------------------------------------
     *  Simple ReferenceTracker implementation – stores JsonObjects by id.
     * ------------------------------------------------------------- */
    private static class SimpleReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) {
            JsonObject o = map.get(id);
            if (o == null) throw new IllegalStateException("Missing reference id " + id);
            return o;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /* -------------------------------------------------------------
     *  Helper to access private fields of JsonObject via reflection.
     * ------------------------------------------------------------- */
    private static Object getPrivateField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static void setPrivateField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /* -------------------------------------------------------------
     *  1. getSealedSupplier – verify sealed state before/after cleanup.
     * ------------------------------------------------------------- */
    @Test
    public void testSealedSupplierBehaviour() throws Exception {
        TestResolver resolver = new TestResolver(new SimpleReadOptions(),
                                                new SimpleReferenceTracker(),
                                                new Converter());

        // initially not sealed
        assertFalse(resolver.getSealedSupplier().get());

        // invoke cleanup (package‑private) to seal the supplier
        resolver.cleanup();

        // after cleanup the supplier must be sealed (returns true)
        assertTrue(resolver.getSealedSupplier().get());

        // the internal reference to the supplier is cleared – verify via reflection
        Field supplierField = Resolver.class.getDeclaredField("sealedSupplier");
        supplierField.setAccessible(true);
        assertNull(supplierField.get(resolver));
    }

    /* -------------------------------------------------------------
     *  2. push + traverseJsonObject – object already finished is ignored.
     * ------------------------------------------------------------- */
    @Test
    public void testTraverseJsonObjectSkipsFinishedObject() throws Exception {
        TestResolver resolver = new TestResolver(new SimpleReadOptions(),
                                                new SimpleReferenceTracker(),
                                                new Converter());

        JsonObject finished = new JsonObject();
        // mark the object as finished (package‑private flag)
        setPrivateField(finished, "finished", true);
        resolver.push(finished);

        // should complete without exception and leave the stack empty
        resolver.traverseJsonObject(finished);
        assertTrue(resolver.stack.isEmpty());
    }

    /* -------------------------------------------------------------
     *  3. valueToTarget – array of primitives conversion.
     * ------------------------------------------------------------- */
    @Test
    public void testValueToTargetArrayConversion() throws Exception {
        TestResolver resolver = new TestResolver(new SimpleReadOptions(),
                                                new SimpleReferenceTracker(),
                                                new Converter());

        JsonObject arrayObj = new JsonObject();
        // set the expected Java type to int[]
        setPrivateField(arrayObj, "type", int[].class);
        // set items to String values that can be converted to int
        setPrivateField(arrayObj, "items", new Object[] { "10", "20", "30" });

        boolean converted = resolver.valueToTarget(arrayObj);
        assertTrue("valueToTarget should have succeeded", converted);

        // retrieve the created int[] target via reflection
        int[] result = (int[]) getPrivateField(arrayObj, "target");
        assertArrayEquals(new int[] {10, 20, 30}, result);
    }

    /* -------------------------------------------------------------
     *  4. setArrayElement – Object[] path.
     * ------------------------------------------------------------- */
    @Test
    public void testSetArrayElementObjectArray() {
        TestResolver resolver = new TestResolver(new SimpleReadOptions(),
                                                new SimpleReferenceTracker(),
                                                new Converter());

        Object[] arr = new Object[2];
        resolver.setArrayElement(arr, 0, "hello");
        resolver.setArrayElement(arr, 1, 123);

        assertEquals("hello", arr[0]);
        assertEquals(123, arr[1]);
    }

    /* -------------------------------------------------------------
     *  5. setArrayElement – primitive array handling.
     * ------------------------------------------------------------- */
    @Test
    public void testSetArrayElementPrimitiveArrays() {
        TestResolver resolver = new TestResolver(new SimpleReadOptions(),
                                                new SimpleReferenceTracker(),
                                                new Converter());

        int[] intArr = new int[2];
        resolver.setArrayElement(intArr, 0, 42);
        resolver.setArrayElement(intArr, 1, null); // null should become 0 for primitives
        assertArrayEquals(new int[] {42, 0}, intArr);

        boolean[] boolArr = new boolean[2];
        resolver.setArrayElement(boolArr, 0, true);
        resolver.setArrayElement(boolArr, 1, "notBoolean");
        assertArrayEquals(new boolean[] {true, false}, boolArr);
    }

    /* -------------------------------------------------------------
     *  6. setArrayElement – illegal type should throw.
     * ------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testSetArrayElementIllegalTypeThrows() {
        TestResolver resolver = new TestResolver(new SimpleReadOptions(),
                                                new SimpleReferenceTracker(),
                                                new Converter());

        String[] strArr = new String[1];
        // trying to store an Integer into a String[] must fail
        resolver.setArrayElement(strArr, 0, 99);
    }

    /* -------------------------------------------------------------
     *  7. cleanup – verifies internal collections are cleared.
     * ------------------------------------------------------------- */
    @Test
    public void testCleanupClearsInternalState() throws Exception {
        SimpleReadOptions opts = new SimpleReadOptions();
        SimpleReferenceTracker refs = new SimpleReferenceTracker();
        TestResolver resolver = new TestResolver(opts, refs, new Converter());

        // populate a few internal structures
        JsonObject dummy = new JsonObject();
        setPrivateField(dummy, "finished", false);
        resolver.unresolvedRefs.add(new Resolver.UnresolvedReference(dummy, "field", 1L));
        resolver.mapsToRehash.add(dummy);
        resolver.stack.push(dummy);
        resolver.visited.put(dummy, null);
        resolver.references.put(1L, dummy);
        resolver.missingFields.add(new Resolver.Missingfields(new Object(), "name", "value"));

        // perform cleanup
        resolver.cleanup();

        // verify collections are empty / null via reflection
        assertTrue(resolver.unresolvedRefs.isEmpty());
        assertTrue(resolver.mapsToRehash.isEmpty());
        assertTrue(resolver.stack.isEmpty());
        assertTrue(resolver.visited.isEmpty());
        assertTrue(resolver.missingFields.isEmpty());

        // references and readOptions should be null after cleanup
        Field refsField = Resolver.class.getDeclaredField("references");
        refsField.setAccessible(true);
        assertNull(refsField.get(resolver));

        Field optsField = Resolver.class.getDeclaredField("readOptions");
        optsField.setAccessible(true);
        assertNull(optsField.get(resolver));
    }
}
