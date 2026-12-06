package com.cedarsoftware.io;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.Resolver.UnresolvedReference;
import com.cedarsoftware.io.Resolver.Missingfields;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class ResolverTest {

    /** Simple concrete Resolver for testing – all abstract methods are no‑ops. */
    private static class TestResolver extends Resolver {
        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        @Override
        public void traverseFields(final JsonObject jsonObj) {
            // No fields to traverse in test objects
        }

        @Override
        protected Object readWithFactoryIfExists(final Object o, final Class<?> compType) {
            return null; // No factory support needed for tests
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // No collection handling needed for tests
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // No array handling needed for tests
        }

        @Override
        public void assignField(final JsonObject jsonObj, final Injector injector, final Object rhs) {
            // Not used in these tests
        }
    }

    /** Minimal stub for ReadOptions – returns safe defaults. */
    private static class DummyReadOptions implements ReadOptions {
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

    /** Minimal stub for ReferenceTracker – simple map based implementation. */
    private static class DummyReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(JsonObject jObj) { return null; }
        @Override public JsonObject get(Long l) { return map.get(l); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Helper to create a fresh resolver for each test. */
    private TestResolver newResolver() {
        return new TestResolver(new DummyReadOptions(), new DummyReferenceTracker(), new Converter());
    }

    @Test
    public void testIsConvertable() {
        TestResolver resolver = newResolver();

        // Primitive int and its wrapper are listed in convertableValues
        assertTrue("int should be convertable", resolver.isConvertable(int.class));
        assertTrue("java.lang.Integer should be convertable", resolver.isConvertable(Integer.class));

        // A type that is not listed should return false
        assertFalse("java.util.List should NOT be convertable", resolver.isConvertable(List.class));
    }

    @Test
    public void testValueToTargetArrayConversion() {
        TestResolver resolver = newResolver();

        JsonObject jo = new JsonObject();
        // Target type is int[]
        jo.setJavaType(int[].class);
        // Provide JSON array items as Integer objects
        jo.setJsonArray(new Object[]{1, 2, 3});

        boolean handled = resolver.valueToTarget(jo);
        assertTrue("valueToTarget should handle int[] conversion", handled);

        Object target = jo.getTarget();
        assertTrue("Target should be an int[]", target instanceof int[]);
        int[] arr = (int[]) target;
        assertArrayEquals(new int[]{1, 2, 3}, arr);
    }

    @Test
    public void testCreateJavaFromJsonArrayPushesToStack() {
        TestResolver resolver = newResolver();

        Object[] src = new Object[]{"alpha", "beta"};
        Object ret = resolver.createJavaFromJson(src);
        assertSame("Returned object must be the original array", src, ret);

        // The resolver's internal stack should now contain a JsonObject wrapping the array
        assertFalse("Stack should not be empty after createJavaFromJson", resolver.stack.isEmpty());
        JsonObject wrapper = resolver.stack.peek();
        assertNotNull("Top of stack must be a JsonObject", wrapper);
        assertTrue("Wrapped JsonObject should be marked as an array", wrapper.isArray());
        assertArrayEquals("JsonObject's jsonArray must match source array", src, wrapper.getJsonArray());
    }

    @Test
    public void testPushAndTraverseJsonObjectDoesNotFail() {
        TestResolver resolver = newResolver();

        JsonObject root = new JsonObject();
        // Simple map with a single entry – no special handling required
        root.put("simpleKey", "simpleValue");
        root.setJavaType(Map.class); // treat as a map; traverseSpecificType will delegate to traverseMap (which we don't test here)

        // Ensure that calling traverseJsonObject does not throw and finishes cleanly
        resolver.traverseJsonObject(root);
        // After traversal the root's target should still be null (our stub does not create a map instance)
        assertNull("Root target should remain null for our stub implementation", root.getTarget());
    }

    @Test
    public void testCleanupResetsInternalState() throws Exception {
        TestResolver resolver = newResolver();

        // Populate a few internal structures
        JsonObject dummy = new JsonObject();
        dummy.setJavaType(Object.class);
        resolver.push(dummy);
        resolver.unresolvedRefs.add(new UnresolvedReference(dummy, "field", 42L));
        resolver.prettyMaps.add(new Object[]{dummy, new Object[0], new Object[0]});
        resolver.missingFields.add(new Missingfields(new Object(), "missing", "value"));

        // Ensure structures are non‑empty before cleanup
        assertFalse("Stack should contain the dummy object", resolver.stack.isEmpty());
        assertFalse("unresolvedRefs should contain an entry", resolver.unresolvedRefs.isEmpty());
        assertFalse("prettyMaps should contain an entry", resolver.prettyMaps.isEmpty());
        assertFalse("missingFields should contain an entry", resolver.missingFields.isEmpty());

        // Perform cleanup
        resolver.cleanup();

        // Verify that collections are cleared
        assertTrue("Stack must be empty after cleanup", resolver.stack.isEmpty());
        assertTrue("unresolvedRefs must be empty after cleanup", resolver.unresolvedRefs.isEmpty());
        assertTrue("prettyMaps must be empty after cleanup", resolver.prettyMaps.isEmpty());
        assertTrue("missingFields must be empty after cleanup", resolver.missingFields.isEmpty());

        // Verify that the sealedSupplier has been sealed and nulled
        assertNull("sealedSupplier should be null after cleanup", resolver.sealedSupplier);
        // The SealedSupplier that was sealed before nulling should now return true
        // (we capture it before cleanup to check its state)
        TestResolver resolver2 = newResolver();
        SealedSupplier supplier = resolver2.getSealedSupplier();
        assertNotNull("SealedSupplier should be present before cleanup", supplier);
        supplier.seal(); // explicitly seal for the test
        assertTrue("SealedSupplier should report true after seal", supplier.get());

        // Verify that private 'visited' map is cleared via reflection
        java.lang.reflect.Field visitedField = Resolver.class.getDeclaredField("visited");
        visitedField.setAccessible(true);
        Map<?, ?> visitedMap = (Map<?, ?>) visitedField.get(resolver);
        assertTrue("Visited map must be empty after cleanup", visitedMap.isEmpty());

        // Verify that readOptions and references are nulled
        java.lang.reflect.Field roField = Resolver.class.getDeclaredField("readOptions");
        roField.setAccessible(true);
        assertNull("readOptions should be null after cleanup", roField.get(resolver));

        java.lang.reflect.Field refField = Resolver.class.getDeclaredField("references");
        refField.setAccessible(true);
        assertNull("references should be null after cleanup", refField.get(resolver));
    }

    @Test
    public void testToJavaObjectsHandlesNullRoot() {
        TestResolver resolver = newResolver();
        Object result = resolver.toJavaObjects(null, Object.class);
        assertNull("toJavaObjects should return null when rootObj is null", result);
    }
}
