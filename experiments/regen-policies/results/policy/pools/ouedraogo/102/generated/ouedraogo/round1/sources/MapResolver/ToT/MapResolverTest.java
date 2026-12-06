package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandle;
import java.util.*;

import static org.junit.Assert.*;

public class MapResolverTest {

    /** Minimal stub for ReadOptions that returns safe defaults. */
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
        @Override public String getTypeNameAlias(String typeName) { return typeName; }
        @Override public boolean isClassCoerced(Class<?> clazz) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return c; }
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

    /** Minimal stub for ReferenceTracker that stores JsonObjects by id. */
    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) {
            JsonObject o = map.get(id);
            if (o == null) throw new IllegalArgumentException("Missing reference " + id);
            return o;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Very permissive Converter that supports any conversion by simple casting. */
    private static class StubConverter implements Converter {
        @Override public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
            // allow conversion when target is assignable from source or both are Number types
            if (target.isAssignableFrom(source)) return true;
            if (Number.class.isAssignableFrom(source) && Number.class.isAssignableFrom(target)) return true;
            return false;
        }

        @Override public Object convert(Object source, Class<?> target) {
            // Simple numeric conversion
            if (source instanceof Number && Number.class.isAssignableFrom(target)) {
                Number n = (Number) source;
                if (target == Integer.class) return n.intValue();
                if (target == Long.class) return n.longValue();
                if (target == Short.class) return n.shortValue();
                if (target == Double.class) return n.doubleValue();
                if (target == Float.class) return n.floatValue();
                if (target == Byte.class) return n.byteValue();
            }
            // For everything else just return the source (assume compatible)
            return source;
        }

        // The other methods required by the Converter interface are not used in the tests.
        @Override public boolean isConversionSupportedFor(Type source, Type target) { return true; }
        @Override public Object convert(Object source, Type target) { return source; }
        @Override public Object convert(Object source, Class<?> target) { return convert(source, target); }
        @Override public Object convert(Object source, Type target) { return source; }
        @Override public Object convert(Object source, Class<?> target, String format) { return source; }
        @Override public Object convert(Object source, Type target, String format) { return source; }
        @Override public boolean isConversionSupportedFor(Class<?> source, Type target) { return true; }
        @Override public boolean isConversionSupportedFor(Type source, Class<?> target) { return true; }
        @Override public boolean isConversionSupportedFor(Object source, Class<?> target) { return true; }
        @Override public boolean isConversionSupportedFor(Object source, Type target) { return true; }
    }

    /** Concrete subclass exposing protected members for testing. */
    private static class TestableMapResolver extends MapResolver {
        TestableMapResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        // expose protected methods
        @Override public Object readWithFactoryIfExists(Object o, Type compType) { return super.readWithFactoryIfExists(o, compType); }

        public void publicTraverseArray(JsonObject jsonObj) { super.traverseArray(jsonObj); }

        public void publicTraverseCollection(JsonObject jsonObj) { super.traverseCollection(jsonObj); }

        public Object publicResolveArray(Type suggestedType, List<Object> list) { return super.resolveArray(suggestedType, list); }

        public void publicSetArrayElement(Object array, int index, Object element) { super.setArrayElement(array, index, element); }
    }

    /** Helper to create a simple JsonObject with items. */
    private JsonObject jsonObjectWithItems(Object... items) {
        JsonObject jo = new JsonObject();
        jo.setItems(items);
        return jo;
    }

    @Test
    public void testReadWithFactoryIfExistsReturnsNull() {
        TestableMapResolver resolver = new TestableMapResolver(new StubReadOptions(),
                new StubReferenceTracker(), new StubConverter());
        assertNull("readWithFactoryIfExists should always return null", resolver.readWithFactoryIfExists(new Object(), null));
    }

    @Test
    public void testTraverseArraySimpleConversion() {
        // target array of Integer, source element is Long that should be converted to Integer
        Integer[] targetArray = new Integer[1];
        JsonObject jsonObj = new JsonObject();
        jsonObj.setItems(new Object[]{ 42L });               // Long value
        jsonObj.setTarget(targetArray);                     // set the array to be populated

        TestableMapResolver resolver = new TestableMapResolver(new StubReadOptions(),
                new StubReferenceTracker(), new StubConverter());

        resolver.publicTraverseArray(jsonObj);

        assertNotNull("Target array should not be null", targetArray);
        assertEquals("Converted Integer value expected", Integer.valueOf(42), targetArray[0]);
        assertTrue("JsonObject should be marked finished", jsonObj.isFinished);
    }

    @Test
    public void testTraverseArrayNestedArrayHandling() {
        // Create a target array of Object[] (2 dimensions) to allow nested array handling
        Object[][] targetArray = (Object[][]) java.lang.reflect.Array.newInstance(Object[].class, 2);
        JsonObject jsonObj = new JsonObject();
        // First element is a nested plain Java array, second is a simple String
        jsonObj.setItems(new Object[]{ new Object[]{ "inner1", "inner2" }, "outer" });
        jsonObj.setTarget(targetArray);

        TestableMapResolver resolver = new TestableMapResolver(new StubReadOptions(),
                new StubReferenceTracker(), new StubConverter());

        resolver.publicTraverseArray(jsonObj);

        // After processing, the first element should have been replaced with a new Object[] (created via handleNestedArray)
        assertNotNull("First nested element should be non‑null", targetArray[0]);
        assertTrue("First nested element should be an array", targetArray[0].getClass().isArray());

        // The second element is a simple String and should be placed directly
        assertEquals("Second element should be the original string", "outer", targetArray[1]);
    }

    @Test
    public void testTraverseCollectionSimpleElements() {
        // JsonObject representing a collection with primitive elements
        JsonObject jsonObj = new JsonObject();
        jsonObj.setItems(new Object[]{ "a", true, 123L, 45.6 });

        TestableMapResolver resolver = new TestableMapResolver(new StubReadOptions(),
                new StubReferenceTracker(), new StubConverter());

        resolver.publicTraverseCollection(jsonObj);

        // The target should be a Collection (ArrayList by default)
        Object target = jsonObj.getTarget();
        assertTrue("Target should be a Collection", target instanceof Collection);
        Collection<?> col = (Collection<?>) target;
        assertEquals("Collection size should match items", 4, col.size());
        assertTrue(col.contains("a"));
        assertTrue(col.contains(true));
        assertTrue(col.contains(123L));
        assertTrue(col.contains(45.6));
        assertTrue("JsonObject should be marked finished", jsonObj.isFinished);
    }

    @Test
    public void testResolveArrayWithNonCollectionCreatesArray() {
        // Provide a list of Strings and request a String[] array
        List<Object> list = Arrays.asList("one", "two", "three");
        Type suggestedType = String[].class; // raw type is an array, not a Collection

        TestableMapResolver resolver = new TestableMapResolver(new StubReadOptions(),
                new StubReferenceTracker(), new StubConverter());

        Object result = resolver.publicResolveArray(suggestedType, list);
        assertTrue("Result should be a JsonObject", result instanceof JsonObject);
        JsonObject jsonResult = (JsonObject) result;

        // The target should be a String[] array with the same content
        Object target = jsonResult.getTarget();
        assertTrue("Target should be an array", target.getClass().isArray());
        assertEquals("Array component type should be String", String.class, target.getClass().getComponentType());

        String[] array = (String[]) target;
        assertArrayEquals("Array contents should match the original list", new String[]{"one","two","three"}, array);
    }

    @Test
    public void testResolveArrayWithNullSuggestedTypeReturnsObjectArray() {
        List<Object> list = Arrays.asList(1, "two", true);
        TestableMapResolver resolver = new TestableMapResolver(new StubReadOptions(),
                new StubReferenceTracker(), new StubConverter());

        Object result = resolver.publicResolveArray(null, list);
        assertTrue("Result should be a JsonObject", result instanceof JsonObject);
        JsonObject jsonResult = (JsonObject) result;

        // Since suggestedType is null, the target should be a plain Object[]
        Object target = jsonResult.getTarget();
        assertTrue("Target should be an Object[]", target instanceof Object[]);
        assertArrayEquals("Array contents should match the list order", list.toArray(), (Object[]) target);
    }
}
