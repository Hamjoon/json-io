package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver.UnresolvedReference;
import com.cedarsoftware.io.Resolver.Missingfields;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.*;
import static org.junit.Assert.*;

public class ResolverTest {

    /* -------------------------------------------------------------
     * Minimal helper implementations required to instantiate Resolver
     * ------------------------------------------------------------- */
    private static class MinimalReadOptions implements ReadOptions {
        private final Map<Class<?>, Class<?>> coerced = new HashMap<>();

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
        @Override public Class<?> getCoercedClass(Class<?> c) { return coerced.get(c); }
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

    private static class MinimalReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) { JsonObject o = map.get(id); if (o == null) throw new IllegalArgumentException("Missing id " + id); return o; }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    private static class MinimalConverter implements Converter {
        @Override public boolean isSimpleTypeConversionSupported(Class<?> from, Class<?> to) {
            // support a few primitive/wrapper conversions and String → Integer
            if (to.isPrimitive()) return true;
            if (Number.class.isAssignableFrom(to) && Number.class.isAssignableFrom(from)) return true;
            if (to == String.class) return true;
            if (to == Integer.class && from == String.class) return true;
            return false;
        }

        @Override public Object convert(Object source, Class<?> target) {
            if (source == null) return null;
            if (target.isInstance(source)) return source;
            if (target == Integer.class && source instanceof String) {
                return Integer.valueOf((String) source);
            }
            if (target == int.class && source instanceof Number) {
                return ((Number) source).intValue();
            }
            if (target == long.class && source instanceof Number) {
                return ((Number) source).longValue();
            }
            if (target == double.class && source instanceof Number) {
                return ((Number) source).doubleValue();
            }
            if (target == String.class) {
                return source.toString();
            }
            // fallback – just return source (used for collections etc.)
            return source;
        }

        @Override public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
            return isSimpleTypeConversionSupported(source, target);
        }
    }

    /* -------------------------------------------------------------
     * Concrete Resolver implementation for testing (no‑op abstract methods)
     * ------------------------------------------------------------- */
    private static class TestResolver extends Resolver {
        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object readWithFactoryIfExists(Object o, Type compType) { return null; }

        @Override protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object resolveArray(Type suggestedType, List<Object> list) { return null; }
    }

    /* -------------------------------------------------------------
     * Helper to create a JsonObject with a specific raw type and optional value
     * ------------------------------------------------------------- */
    private JsonObject buildJsonObject(Class<?> rawType, Object value) {
        JsonObject jo = new JsonObject();
        // The JsonObject class (not fully shown) has a protected field “type” that can be set via put("@type", …)
        // The library uses setType internally; we can achieve the same by calling the public put method.
        jo.put("@type", rawType.getName());
        if (value != null) {
            jo.setValue(value);
        }
        return jo;
    }

    /* -------------------------------------------------------------
     * 1. Basic accessor tests
     * ------------------------------------------------------------- */
    @Test
    public void testAccessorsReturnSuppliedInstances() {
        MinimalReadOptions ro = new MinimalReadOptions();
        MinimalReferenceTracker rt = new MinimalReferenceTracker();
        MinimalConverter cv = new MinimalConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        assertSame(ro, resolver.getReadOptions());
        assertSame(rt, resolver.getReferences());
        assertSame(cv, resolver.getConverter());
        assertNotNull(resolver.getSealedSupplier());
    }

    /* -------------------------------------------------------------
     * 2. push() and internal stack behaviour
     * ------------------------------------------------------------- */
    @Test
    public void testPushAddsObjectToStack() {
        TestResolver resolver = new TestResolver(new MinimalReadOptions(),
                                                new MinimalReferenceTracker(),
                                                new MinimalConverter());

        JsonObject obj = new JsonObject();
        resolver.push(obj);
        // The stack is a protected field; we can verify by calling traverseJsonObject which will pop it.
        JsonObject result = resolver.traverseJsonObject(obj);
        // Since the object has no target, traverseJsonObject returns null (no conversion performed)
        assertNull(result);
    }

    /* -------------------------------------------------------------
     * 3. setArrayElement – successful assignments for Object[] and primitives
     * ------------------------------------------------------------- */
    @Test
    public void testSetArrayElementObjectArray() {
        TestResolver resolver = new TestResolver(new MinimalReadOptions(),
                                                new MinimalReferenceTracker(),
                                                new MinimalConverter());

        Object[] arr = new Object[3];
        resolver.setArrayElement(arr, 1, "hello");
        assertEquals("hello", arr[1]);
    }

    @Test
    public void testSetArrayElementPrimitiveIntArray() {
        TestResolver resolver = new TestResolver(new MinimalReadOptions(),
                                                new MinimalReferenceTracker(),
                                                new MinimalConverter());

        int[] arr = new int[2];
        resolver.setArrayElement(arr, 0, 42);
        resolver.setArrayElement(arr, 1, null); // null should become 0 for primitives
        assertArrayEquals(new int[]{42, 0}, arr);
    }

    @Test
    public void testSetArrayElementCharArray() {
        TestResolver resolver = new TestResolver(new MinimalReadOptions(),
                                                new MinimalReferenceTracker(),
                                                new MinimalConverter());

        char[] arr = new char[2];
        resolver.setArrayElement(arr, 0, 'x');
        resolver.setArrayElement(arr, 1, "yz"); // first char of string
        assertArrayEquals(new char[]{'x', 'y'}, arr);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetArrayElementIncompatibleTypeThrows() {
        TestResolver resolver = new TestResolver(new MinimalReadOptions(),
                                                new MinimalReferenceTracker(),
                                                new MinimalConverter());

        int[] arr = new int[1];
        // Trying to store a String into an int[] should cause IllegalArgumentException
        resolver.setArrayElement(arr, 0, "not a number");
    }

    /* -------------------------------------------------------------
     * 4. valueToTarget – simple primitive conversion
     * ------------------------------------------------------------- */
    @Test
    public void testValueToTargetSimplePrimitive() {
        MinimalReadOptions ro = new MinimalReadOptions();
        MinimalReferenceTracker rt = new MinimalReferenceTracker();
        MinimalConverter cv = new MinimalConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        JsonObject jo = new JsonObject();
        jo.put("@type", int.class.getName()); // set raw type to int
        jo.setValue("123"); // source value is a String
        boolean converted = resolver.valueToTarget(jo);
        assertTrue("valueToTarget should succeed", converted);
        assertEquals(123, jo.getTarget()); // target should be primitive int boxed as Integer
    }

    @Test
    public void testValueToTargetArrayOfPrimitives() {
        MinimalReadOptions ro = new MinimalReadOptions();
        MinimalReferenceTracker rt = new MinimalReferenceTracker();
        MinimalConverter cv = new MinimalConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        JsonObject jo = new JsonObject();
        jo.put("@type", int[].class.getName()); // set raw type to int[]
        jo.setItems(new Object[] { "1", "2", "3" }); // each item is a String
        boolean converted = resolver.valueToTarget(jo);
        assertTrue(converted);
        int[] result = (int[]) jo.getTarget();
        assertArrayEquals(new int[]{1, 2, 3}, result);
    }

    /* -------------------------------------------------------------
     * 5. createInstance – uses DEFAULT_INSTANTIATORS for known collections
     * ------------------------------------------------------------- */
    @Test
    public void testCreateInstanceUsesDefaultInstantiatorForArrayList() {
        MinimalReadOptions ro = new MinimalReadOptions();
        MinimalReferenceTracker rt = new MinimalReferenceTracker();
        MinimalConverter cv = new MinimalConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        JsonObject jo = new JsonObject();
        jo.put("@type", ArrayList.class.getName()); // raw type = ArrayList
        Object instance = resolver.createInstance(jo);
        assertTrue(instance instanceof ArrayList);
        // Ensure the JsonObject now references the created instance as its target
        assertSame(instance, jo.getTarget());
    }

    @Test
    public void testCreateInstanceFallsBackToConverterForSimpleType() {
        MinimalReadOptions ro = new MinimalReadOptions();
        MinimalReferenceTracker rt = new MinimalReferenceTracker();
        MinimalConverter cv = new MinimalConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        JsonObject jo = new JsonObject();
        jo.put("@type", Integer.class.getName());
        jo.setValue("77");
        Object instance = resolver.createInstance(jo);
        // The converter should turn the String into Integer and mark the object finished
        assertEquals(Integer.valueOf(77), instance);
        assertTrue(jo.isFinished);
    }

    /* -------------------------------------------------------------
     * 6. Edge case – createInstance with unknown type and no factory
     * ------------------------------------------------------------- */
    @Test
    public void testCreateInstanceUnknownTypeCreatesPlainObject() {
        MinimalReadOptions ro = new MinimalReadOptions();
        MinimalReferenceTracker rt = new MinimalReferenceTracker();
        MinimalConverter cv = new MinimalConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        JsonObject jo = new JsonObject();
        jo.put("@type", Object.class.getName()); // raw type = Object (no special handling)
        Object instance = resolver.createInstance(jo);
        // For plain Object, the resolver creates a new JsonObject (Map‑like) when returning Java objects is disabled.
        // In our MinimalReadOptions isReturningJavaObjects() == true, so a plain Object instance should be created.
        assertNotNull(instance);
        // The target should be the newly created instance.
        assertSame(instance, jo.getTarget());
    }

    /* -------------------------------------------------------------
     * 7. verify that cleanup clears internal collections
     * ------------------------------------------------------------- */
    @Test
    public void testCleanupResetsState() throws Exception {
        MinimalReadOptions ro = new MinimalReadOptions();
        MinimalReferenceTracker rt = new MinimalReferenceTracker();
        MinimalConverter cv = new MinimalConverter();

        TestResolver resolver = new TestResolver(ro, rt, cv);

        // Populate a few internal structures
        resolver.unresolvedRefs.add(new UnresolvedReference(new JsonObject(), "field", 1L));
        resolver.mapsToRehash.add(new JsonObject());
        resolver.missingFields.add(new Missingfields(new Object(), "name", "value"));
        resolver.stack.push(new JsonObject());

        // Invoke the private cleanup method via reflection
        java.lang.reflect.Method m = Resolver.class.getDeclaredMethod("cleanup");
        m.setAccessible(true);
        m.invoke(resolver);

        // After cleanup, internal collections should be empty and references cleared
        assertTrue(resolver.unresolvedRefs.isEmpty());
        assertTrue(resolver.mapsToRehash.isEmpty());
        assertTrue(resolver.missingFields.isEmpty());
        assertTrue(resolver.stack.isEmpty());
        assertNull(resolver.getReferences()); // references set to null in cleanup
        assertNull(resolver.getReadOptions()); // readOptions set to null
        assertNotNull(resolver.getSealedSupplier()); // sealedSupplier is null after cleanup; we only verify no NPE on get
    }
}
