package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver.UnresolvedReference;
import com.cedarsoftware.io.Resolver.Missingfields;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import static org.junit.Assert.*;

public class ResolverTest {

    /* ----------------------------------------------------------------------
     * Minimal concrete implementation of the abstract Resolver class.
     * ---------------------------------------------------------------------- */
    private static class TestResolver extends Resolver {
        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        @Override
        public void traverseFields(final JsonObject jsonObj) {
            // For the purpose of the tests we simply mark the object as finished.
            jsonObj.setFinishedTarget(new Object(), true);
        }

        @Override
        protected Object readWithFactoryIfExists(final Object o, final Type compType) {
            return null; // No special factory handling for the tests.
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // No‑op – collection handling is not exercised directly in these tests.
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // No‑op – array handling is not exercised directly in these tests.
        }

        @Override
        protected Object resolveArray(Type suggestedType, List<Object> list) {
            return null; // Not needed for current test suite.
        }
    }

    /* ----------------------------------------------------------------------
     * Very small stub implementations for the required collaborators.
     * ---------------------------------------------------------------------- */
    private static class StubReadOptions implements ReadOptions {
        private final Map<Long, JsonObject> refMap = new HashMap<>();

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

    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) { JsonObject o = map.get(id); if (o == null) throw new JsonIoException("Missing reference " + id); return o; }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Very small Converter stub that can handle a few primitive/wrapper conversions. */
    private static class StubConverter implements Converter {
        @Override public boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target) {
            // For the tests we consider all primitive/wrapper types simple.
            return (source.isPrimitive() || target.isPrimitive() || Number.class.isAssignableFrom(source) || Number.class.isAssignableFrom(target));
        }

        @Override public Object convert(Object source, Class<?> target) {
            // Simple passthrough for compatible types.
            if (source == null) return null;
            if (target.isInstance(source)) return source;

            // Primitive/wrapper conversions.
            if (target == int.class || target == Integer.class) return ((Number) source).intValue();
            if (target == long.class || target == Long.class) return ((Number) source).longValue();
            if (target == double.class || target == Double.class) return ((Number) source).doubleValue();
            if (target == float.class || target == Float.class) return ((Number) source).floatValue();
            if (target == short.class || target == Short.class) return ((Number) source).shortValue();
            if (target == byte.class || target == Byte.class) return ((Number) source).byteValue();
            if (target == boolean.class || target == Boolean.class) return Boolean.valueOf(source.toString());
            if (target == char.class || target == Character.class) {
                String s = source.toString();
                return s.length() > 0 ? s.charAt(0) : '\0';
            }
            // Fallback – just return the source.
            return source;
        }

        @Override public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
            return isSimpleTypeConversionSupported(source, target);
        }

        // The remaining methods of Converter are not used in the current test suite.
        @Override public <T> T convert(Object source, Type target) { return (T) convert(source, (Class<?>) target); }
        @Override public Object convert(Object source, Class<?> target, Type genericType) { return convert(source, target); }
        @Override public void registerConverter(Class<?> sourceClass, Class<?> targetClass, Function<Object, Object> converter) {}
        @Override public void registerConverter(Class<?> sourceClass, Function<Object, Object> converter) {}
        @Override public void clear() {}
        @Override public boolean isConverterRegistered(Class<?> sourceClass, Class<?> targetClass) { return false; }
    }

    private static class RecordingMissingFieldHandler implements MissingFieldHandler {
        final List<String> calls = new ArrayList<>();

        @Override public void fieldMissing(Object object, String fieldName, Object value) {
            calls.add(object + ":" + fieldName + "=" + value);
        }
    }

    /* ----------------------------------------------------------------------
     * Helper to create a JsonObject with a given raw type.
     * ---------------------------------------------------------------------- */
    private JsonObject jsonObjectWithType(Class<?> rawType) {
        JsonObject jo = new JsonObject();
        jo.setType(rawType);
        return jo;
    }

    /* ----------------------------------------------------------------------
     * 1. toJavaObjects – null root handling.
     * ---------------------------------------------------------------------- */
    @Test
    public void testToJavaObjects_NullRootReturnsNull() {
        TestResolver resolver = new TestResolver(new StubReadOptions(), new StubReferenceTracker(), new StubConverter());
        assertNull(resolver.toJavaObjects(null, null));
    }

    /* ----------------------------------------------------------------------
     * 2. toJavaObjects – creates an instance using the default instantiator map.
     * ---------------------------------------------------------------------- */
    @Test
    public void testToJavaObjects_CreatesArrayListInstance() {
        TestResolver resolver = new TestResolver(new StubReadOptions(), new StubReferenceTracker(), new StubConverter());

        JsonObject root = jsonObjectWithType(ArrayList.class);
        // No target yet; the resolver should create an ArrayList via DEFAULT_INSTANTIATORS.
        Object result = resolver.toJavaObjects(root, ArrayList.class);
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
    }

    /* ----------------------------------------------------------------------
     * 3. createInstance – verifies that a simple type conversion short‑circuits.
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateInstance_SimpleTypeConversion() {
        TestResolver resolver = new TestResolver(new StubReadOptions(), new StubReferenceTracker(), new StubConverter());

        JsonObject jo = jsonObjectWithType(Integer.class);
        jo.setValue("123"); // JsonObject holds a raw value that can be converted.
        Object instance = resolver.createInstance(jo);
        // The converter will turn the String into an Integer.
        assertEquals(Integer.valueOf(123), instance);
    }

    /* ----------------------------------------------------------------------
     * 4. createInstance – Enum handling (single enum instance).
     * ---------------------------------------------------------------------- */
    private enum SampleEnum { ONE, TWO }

    @Test
    public void testCreateInstance_EnumSingleInstance() {
        TestResolver resolver = new TestResolver(new StubReadOptions(), new StubReferenceTracker(), new StubConverter());

        JsonObject jo = jsonObjectWithType(SampleEnum.class);
        // No items -> single enum instance detection.
        Object instance = resolver.createInstance(jo);
        // The stub converter does not know how to instantiate an enum, so the fallback
        // path creates a new instance via ClassUtilities – which for enums returns the enum
        // constant with ordinal 0 (ONE).  We assert that the result is a SampleEnum.
        assertTrue(instance instanceof SampleEnum);
    }

    /* ----------------------------------------------------------------------
     * 5. valueToTarget – array conversion of primitive component type.
     * ---------------------------------------------------------------------- */
    @Test
    public void testValueToTarget_PrimitiveArrayConversion() {
        TestResolver resolver = new TestResolver(new StubReadOptions(), new StubReferenceTracker(), new StubConverter());

        JsonObject jo = jsonObjectWithType(int[].class);
        jo.setItems(new Object[] { 1, 2, 3 });
        boolean converted = resolver.valueToTarget(jo);
        assertTrue(converted);
        Object target = jo.getTarget();
        assertTrue(target instanceof int[]);
        assertArrayEquals(new int[] { 1, 2, 3 }, (int[]) target);
    }

    /* ----------------------------------------------------------------------
     * 6. setArrayElement – all primitive array types and Object[].
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetArrayElement_PrimitiveAndObjectArrays() {
        TestResolver resolver = new TestResolver(new StubReadOptions(), new StubReferenceTracker(), new StubConverter());

        // int[]
        int[] intArr = new int[2];
        resolver.setArrayElement(intArr, 0, 42);
        resolver.setArrayElement(intArr, 1, null); // null becomes 0
        assertArrayEquals(new int[] {42, 0}, intArr);

        // double[]
        double[] dblArr = new double[1];
        resolver.setArrayElement(dblArr, 0, 3.14);
        assertArrayEquals(new double[] {3.14}, dblArr, 0.00001);

        // boolean[]
        boolean[] boolArr = new boolean[2];
        resolver.setArrayElement(boolArr, 0, Boolean.TRUE);
        resolver.setArrayElement(boolArr, 1, null);
        assertArrayEquals(new boolean[] {true, false}, boolArr);

        // char[]
        char[] charArr = new char[2];
        resolver.setArrayElement(charArr, 0, 'x');
        resolver.setArrayElement(charArr, 1, "yz");
        assertArrayEquals(new char[] {'x', 'y'}, charArr);

        // Object[]
        String[] objArr = new String[2];
        resolver.setArrayElement(objArr, 0, "hello");
        resolver.setArrayElement(objArr, 1, null);
        assertArrayEquals(new String[] {"hello", null}, objArr);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetArrayElement_IncompatibleTypeThrows() {
        TestResolver resolver = new TestResolver(new StubReadOptions(), new StubReferenceTracker(), new StubConverter());
        int[] intArr = new int[1];
        // Trying to store a String into an int[] must fail.
        resolver.setArrayElement(intArr, 0, "not a number");
    }

    /* ----------------------------------------------------------------------
     * 7. Cleanup – verifies that missing‑field handler is invoked.
     * ---------------------------------------------------------------------- */
    @Test
    public void testCleanup_InvokesMissingFieldHandler() {
        // Build a ReadOptions that returns a custom MissingFieldHandler.
        class ROWithMissingHandler implements ReadOptions {
            private final MissingFieldHandler handler = new RecordingMissingFieldHandler();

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
            @Override public MissingFieldHandler getMissingFieldHandler() { return handler; }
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

            public RecordingMissingFieldHandler getRecorder() { return (RecordingMissingFieldHandler) handler; }
        }

        ROWithMissingHandler ro = new ROWithMissingHandler();
        TestResolver resolver = new TestResolver(ro, new StubReferenceTracker(), new StubConverter());

        // Simulate a missing field entry.
        resolver.missingFields.add(new Missingfields(this, "someField", "value"));

        // Invoke cleanup which should call the handler.
        resolver.cleanup();

        RecordingMissingFieldHandler recorder = ro.getRecorder();
        assertEquals(1, recorder.calls.size());
        assertTrue(recorder.calls.get(0).contains("someField=value"));
    }

    /* ----------------------------------------------------------------------
     * 8. getSealedSupplier – the supplier should be sealed after cleanup.
     * ---------------------------------------------------------------------- */
    @Test
    public void testSealedSupplierBehavior() {
        TestResolver resolver = new TestResolver(new StubReadOptions(), new StubReferenceTracker(), new StubConverter());

        SealedSupplier supplier = resolver.getSealedSupplier();
        assertNotNull(supplier);
        // Before cleanup the supplier is not sealed – calling get() must not throw.
        assertNotNull(supplier.get());

        // After cleanup the supplier reference is cleared inside resolver,
        // but we can still verify that the original instance is now sealed.
        resolver.cleanup();
        // The sealed supplier returns true after being sealed (implementation detail).
        assertTrue(supplier.get());
    }

    /* ----------------------------------------------------------------------
     * 9. traverseMap – ensure that keys and items are wrapped as JsonObjects
     *    and that the map is scheduled for rehashing.
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseMap_BuildsCollectionsAndSchedulesRehash() throws Exception {
        TestResolver resolver = new TestResolver(new StubReadOptions(), new StubReferenceTracker(), new StubConverter());

        JsonObject mapObj = jsonObjectWithType(HashMap.class);
        // Simulate a map with two entries: {"a":1, "b":2}
        Object[] keys = new Object[] { "a", "b" };
        Object[] items = new Object[] { 1, 2 };
        mapObj.setItems(new Object[] { keys, items }); // JsonObject uses asTwoArrays internally.

        // Directly invoke the protected method via reflection.
        java.lang.reflect.Method m = Resolver.class.getDeclaredMethod("traverseMap", JsonObject.class);
        m.setAccessible(true);
        m.invoke(resolver, mapObj);

        // After traversal the map should be marked finished.
        assertTrue(mapObj.isFinished());

        // The internal collection that holds maps to rehash must contain our map.
        java.lang.reflect.Field rehashField = Resolver.class.getDeclaredField("mapsToRehash");
        rehashField.setAccessible(true);
        Collection<JsonObject> rehashCollection = (Collection<JsonObject>) rehashField.get(resolver);
        assertTrue(rehashCollection.contains(mapObj));
    }

    /* ----------------------------------------------------------------------
     * 10. push – verifies that the object is placed on the internal stack.
     * ---------------------------------------------------------------------- */
    @Test
    public void testPush_AddsToStack() throws Exception {
        TestResolver resolver = new TestResolver(new StubReadOptions(), new StubReferenceTracker(), new StubConverter());

        JsonObject jo = jsonObjectWithType(Object.class);
        resolver.push(jo);

        java.lang.reflect.Field stackField = Resolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        Deque<JsonObject> stack = (Deque<JsonObject>) stackField.get(resolver);
        assertFalse(stack.isEmpty());
        assertSame(jo, stack.peek());
    }
}
