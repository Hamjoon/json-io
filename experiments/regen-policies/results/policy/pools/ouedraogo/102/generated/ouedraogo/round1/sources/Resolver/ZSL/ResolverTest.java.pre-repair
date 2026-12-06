package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver.UnresolvedReference;
import com.cedarsoftware.io.Resolver.Missingfields;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import static org.junit.Assert.*;

public class ResolverTest {

    /** -----------------------------------------------------------------------
     *  Minimal stub implementations of the library interfaces used by Resolver.
     *  -------------------------------------------------------------------- */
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

    private static class DummyReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) {
            JsonObject o = map.get(id);
            if (o == null) throw new IllegalArgumentException("No reference for id " + id);
            return o;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    private static class DummyConverter implements Converter {
        @Override public boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target) {
            // treat the most common simple types as supported
            return (Number.class.isAssignableFrom(source) && Number.class.isAssignableFrom(target))
                    || source == String.class || target == String.class
                    || source == Boolean.class || target == Boolean.class
                    || source == Character.class || target == Character.class;
        }

        @Override public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
            return isSimpleTypeConversionSupported(source, target);
        }

        @Override public <T> T convert(Object source, Class<T> target) {
            if (source == null) return null;
            if (target.isInstance(source)) {
                return target.cast(source);
            }
            if (target == Integer.class) {
                return target.cast(Integer.valueOf(source.toString()));
            }
            if (target == Long.class) {
                return target.cast(Long.valueOf(source.toString()));
            }
            if (target == Double.class) {
                return target.cast(Double.valueOf(source.toString()));
            }
            if (target == Boolean.class) {
                return target.cast(Boolean.valueOf(source.toString()));
            }
            if (target == String.class) {
                return target.cast(source.toString());
            }
            if (target == Character.class) {
                String s = source.toString();
                return target.cast(s.length() > 0 ? s.charAt(0) : '\0');
            }
            throw new IllegalArgumentException("Unsupported conversion");
        }

        // The remaining methods of Converter are not used by Resolver in the tests.
        @Override public Object convert(Object source, Type target) { return convert(source, (Class<?>) target); }
        @Override public Object convert(Object source, Class<?> target, boolean ignoreCase) { return convert(source, target); }
        @Override public boolean isConversionSupportedFor(Type source, Type target) { return false; }
        @Override public boolean isSimpleTypeConversionSupported(Type source, Type target) { return false; }
        @Override public boolean isConversionSupportedFor(Class<?> source, Type target) { return false; }
        @Override public boolean isSimpleTypeConversionSupported(Class<?> source, Type target) { return false; }
    }

    /** -----------------------------------------------------------------------
     *  Concrete test subclass – provides the abstract hooks with no‑op
     *  implementations so we can exercise the protected logic in Resolver.
     *  -------------------------------------------------------------------- */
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

    /** -----------------------------------------------------------------------
     *  Helper to invoke protected methods via reflection.
     *  -------------------------------------------------------------------- */
    private static Object invokeProtected(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /** -----------------------------------------------------------------------
     *  Test that createInstance uses the simple‑type conversion path when the
     *  target type is a primitive wrapper and the Converter can handle it.
     *  -------------------------------------------------------------------- */
    @Test
    public void testCreateInstanceSimpleConversion() throws Exception {
        TestResolver resolver = new TestResolver(new DummyReadOptions(),
                                                new DummyReferenceTracker(),
                                                new DummyConverter());

        JsonObject json = new JsonObject();
        // set the desired target type to Integer.class
        Method setType = JsonObject.class.getDeclaredMethod("setType", Class.class);
        setType.setAccessible(true);
        setType.invoke(json, Integer.class);
        // provide a string value that can be converted to Integer
        json.setValue("42");

        // invoke the protected createInstance method
        Object result = invokeProtected(resolver, "createInstance", new Class[]{JsonObject.class}, json);

        // The JsonObject should now hold the converted Integer as its target
        assertEquals(Integer.valueOf(42), json.getTarget());
        // The returned object must be the same as the target stored in the JsonObject
        assertSame(json.getTarget(), result);
    }

    /** -----------------------------------------------------------------------
     *  Test that createInstance builds an array when the JSON object describes an
     *  array (items are present) and the target type is Object[].class.
     *  -------------------------------------------------------------------- */
    @Test
    public void testCreateInstanceArray() throws Exception {
        TestResolver resolver = new TestResolver(new DummyReadOptions(),
                                                new DummyReferenceTracker(),
                                                new DummyConverter());

        JsonObject json = new JsonObject();
        Method setType = JsonObject.class.getDeclaredMethod("setType", Class.class);
        setType.setAccessible(true);
        setType.invoke(json, Object[].class);

        // simulate an array payload – three simple elements
        json.setItems(new Object[]{ "a", "b", "c" });

        Object result = invokeProtected(resolver, "createInstance", new Class[]{JsonObject.class}, json);

        assertTrue(result.getClass().isArray());
        assertEquals(3, Array.getLength(result));
        assertEquals("a", Array.get(result, 0));
        assertEquals("b", Array.get(result, 1));
        assertEquals("c", Array.get(result, 2));
        // the JsonObject's target should be the newly created array
        assertSame(result, json.getTarget());
    }

    /** -----------------------------------------------------------------------
     *  Verify that setArrayElement correctly handles Object[] and primitive
     *  arrays and throws an IllegalArgumentException for incompatible values.
     *  -------------------------------------------------------------------- */
    @Test
    public void testSetArrayElement() throws Exception {
        TestResolver resolver = new TestResolver(new DummyReadOptions(),
                                                new DummyReferenceTracker(),
                                                new DummyConverter());

        // Object array – straightforward assignment
        Object[] objArray = new Object[2];
        resolver.setArrayElement(objArray, 0, "hello");
        assertEquals("hello", objArray[0]);

        // int primitive array – conversion from Number
        int[] intArray = new int[2];
        resolver.setArrayElement(intArray, 1, 123);
        assertEquals(123, intArray[1]);

        // double primitive array – conversion from Number
        double[] dblArray = new double[1];
        resolver.setArrayElement(dblArray, 0, 3.14);
        assertEquals(3.14, dblArray[0], 0.00001);

        // boolean primitive array – conversion from Boolean
        boolean[] boolArray = new boolean[1];
        resolver.setArrayElement(boolArray, 0, Boolean.TRUE);
        assertTrue(boolArray[0]);

        // char primitive array – conversion from String (first character)
        char[] charArray = new char[1];
        resolver.setArrayElement(charArray, 0, "Z");
        assertEquals('Z', charArray[0]);

        // Attempt to put an incompatible type into an int[] – expect IllegalArgumentException
        try {
            resolver.setArrayElement(intArray, 0, "not a number");
            fail("Expected IllegalArgumentException for incompatible element type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot set"));
        }
    }

    /** -----------------------------------------------------------------------
     *  The push method should place a JsonObject on the internal stack so that
     *  traverseJsonObject processes it.  We verify the stack order by pushing
     *  two objects and checking that the second one is popped first.
     *  -------------------------------------------------------------------- */
    @Test
    public void testPushAndTraverseJsonObjectOrder() throws Exception {
        TestResolver resolver = new TestResolver(new DummyReadOptions(),
                                                new DummyReferenceTracker(),
                                                new DummyConverter());

        JsonObject first = new JsonObject();
        JsonObject second = new JsonObject();

        // push in order: first then second
        resolver.push(first);
        resolver.push(second);

        // The protected 'stack' field is a Deque; we can inspect it via reflection
        Field stackField = Resolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        Deque<JsonObject> stack = (Deque<JsonObject>) stackField.get(resolver);

        // The top of the stack should be 'second'
        assertEquals(second, stack.peek());

        // Now invoke traverseJsonObject – it will pop both elements.
        // Since our concrete implementation does nothing in traversal, we just ensure no exception.
        resolver.traverseJsonObject(first);
        assertTrue(stack.isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  Ensure that getSealedSupplier returns a non‑null supplier and that the
     *  supplier reports true after the resolver has been cleaned up.
     *  -------------------------------------------------------------------- */
    @Test
    public void testSealedSupplierLifecycle() throws Exception {
        TestResolver resolver = new TestResolver(new DummyReadOptions(),
                                                new DummyReferenceTracker(),
                                                new DummyConverter());

        SealedSupplier supplierBefore = resolver.getSealedSupplier();
        assertNotNull(supplierBefore);
        // The supplier initially returns null (not sealed)
        assertNull(supplierBefore.get());

        // invoke the protected cleanup method
        invokeProtected(resolver, "cleanup", new Class[0]);

        // After cleanup the resolver's sealedSupplier field is set to null,
        // but the previously obtained supplier should now be sealed (return true).
        assertTrue(supplierBefore.get());
    }

    /** -----------------------------------------------------------------------
     *  Verify that valueToTarget performs simple conversion for a supported
     *  type (String → Integer) and marks the JsonObject as finished.
     *  -------------------------------------------------------------------- */
    @Test
    public void testValueToTargetSimpleConversion() throws Exception {
        TestResolver resolver = new TestResolver(new DummyReadOptions(),
                                                new DummyReferenceTracker(),
                                                new DummyConverter());

        JsonObject json = new JsonObject();
        // Set type to Integer.class
        Method setType = JsonObject.class.getDeclaredMethod("setType", Class.class);
        setType.setAccessible(true);
        setType.invoke(json, Integer.class);
        // Provide a string value that can be converted
        json.setValue("77");

        boolean converted = resolver.valueToTarget(json);
        assertTrue("valueToTarget should return true for supported conversion", converted);
        assertEquals(Integer.valueOf(77), json.getTarget());

        // Ensure the JsonObject is marked as finished
        Method isFinished = JsonObject.class.getDeclaredMethod("isFinished");
        isFinished.setAccessible(true);
        assertTrue((Boolean) isFinished.invoke(json));
    }

    /** -----------------------------------------------------------------------
     *  Exercise traverseMap – we construct a JsonObject that mimics a map
     *  representation with parallel key/value arrays, then verify that the
     *  internal mapsToRehash collection receives the object for later rehash.
     *  -------------------------------------------------------------------- */
    @Test
    public void testTraverseMapAddsToRehashCollection() throws Exception {
        TestResolver resolver = new TestResolver(new DummyReadOptions(),
                                                new DummyReferenceTracker(),
                                                new DummyConverter());

        // Build a JsonObject representing a map: { "@keys": [1,2], "@items": ["a","b"] }
        JsonObject mapObj = new JsonObject();
        // Use reflection to set the internal flag that makes the object report isMap()
        Method setMapFlag = JsonObject.class.getDeclaredMethod("setMapFlag", boolean.class);
        setMapFlag.setAccessible(true);
        setMapFlag.invoke(mapObj, true);

        // Populate the two parallel arrays
        Object[] keys = new Object[]{1, 2};
        Object[] values = new Object[]{"a", "b"};
        // The asTwoArrays() method is not public; we simulate its effect by setting internal fields.
        // JsonObject stores keys/items in fields named "keys" and "items". Use reflection.
        Field keysField = JsonObject.class.getDeclaredField("keys");
        Field itemsField = JsonObject.class.getDeclaredField("items");
        keysField.setAccessible(true);
        itemsField.setAccessible(true);
        keysField.set(mapObj, keys);
        itemsField.set(mapObj, values);

        // Invoke the protected traverseMap method
        invokeProtected(resolver, "traverseMap", new Class[]{JsonObject.class}, mapObj);

        // Verify that the map object was added to the private mapsToRehash collection
        Field rehashField = Resolver.class.getDeclaredField("mapsToRehash");
        rehashField.setAccessible(true);
        Collection<JsonObject> rehashColl = (Collection<JsonObject>) rehashField.get(resolver);
        assertTrue("mapsToRehash should contain the processed JsonObject", rehashColl.contains(mapObj));
    }
}
