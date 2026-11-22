package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

import static org.junit.Assert.*;

public class MapResolverTest {

    /** Simple POJO used for injector tests */
    public static class Sample {
        public short shortField;
        public int intField;
        public String stringField;
    }

    /** Minimal stub implementation of {@link ReadOptions}. Only the methods used by MapResolver are implemented. */
    private static class StubReadOptions implements ReadOptions {
        private final Map<Class<?>, Map<String, Injector>> injectorMaps = new HashMap<>();
        private final Set<Class<?>> nonReferenceable = new HashSet<>();

        void addInjectorMap(Class<?> clazz, Map<String, Injector> map) {
            injectorMaps.put(clazz, map);
        }

        void addNonReferenceable(Class<?> clazz) {
            nonReferenceable.add(clazz);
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
        @Override public String getTypeNameAlias(String typeName) { return typeName; }
        @Override public boolean isClassCoerced(String className) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return c; }
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return nonReferenceable.contains(clazz); }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return true; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) {
            return injectorMaps.getOrDefault(classToTraverse, Collections.emptyMap());
        }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** Minimal stub for {@link ReferenceTracker}. */
    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        void putReference(Long id, JsonObject obj) {
            map.put(id, obj);
        }

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(JsonObject jObj) { return null; }
        @Override public JsonObject get(Long l) { return map.get(l); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Very small {@link Converter} implementation that can handle the primitive conversions used in the tests. */
    private static class StubConverter implements Converter {
        @Override
        public Object convert(Object source, Class<?> target) {
            if (source == null) return null;
            if (target.isInstance(source)) return source;

            // Primitive wrappers
            if (target == Short.class || target == short.class) {
                return ((Number) source).shortValue();
            }
            if (target == Integer.class || target == int.class) {
                return ((Number) source).intValue();
            }
            if (target == Long.class || target == long.class) {
                return ((Number) source).longValue();
            }
            if (target == Float.class || target == float.class) {
                return ((Number) source).floatValue();
            }
            if (target == Double.class || target == double.class) {
                return ((Number) source).doubleValue();
            }
            if (target == BigDecimal.class) {
                return new BigDecimal(source.toString());
            }
            if (target == BigInteger.class) {
                return new BigInteger(source.toString());
            }
            if (target == String.class) {
                return source.toString();
            }
            // Fallback – just return the source
            return source;
        }

        @Override
        public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
            // For the purpose of the tests we claim every conversion is supported.
            return true;
        }
    }

    /** Concrete subclass exposing the protected constructor and methods for testing. */
    private static class TestMapResolver extends MapResolver {
        TestMapResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            // No-op for testing – method is empty in the production code.
        }
    }

    private StubReadOptions readOptions;
    private StubReferenceTracker referenceTracker;
    private StubConverter converter;
    private TestMapResolver resolver;

    @Before
    public void setUp() throws Exception {
        readOptions = new StubReadOptions();
        referenceTracker = new StubReferenceTracker();
        converter = new StubConverter();

        resolver = new TestMapResolver(readOptions, referenceTracker, converter);
    }

    /** Helper to create an Injector for a field of {@link Sample}. */
    private Injector createInjector(String fieldName) throws NoSuchFieldException {
        Field field = Sample.class.getDeclaredField(fieldName);
        // The unique field name can be any string – we use the field name itself.
        return Injector.create(field, fieldName);
    }

    @Test
    public void testTraverseFields_NullValue() {
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("nullField", null);
        jsonObj.setTarget(new Sample()); // target needed to fetch injector map (may be null)

        resolver.traverseFields(jsonObj);

        assertTrue(jsonObj.containsKey("nullField"));
        assertNull(jsonObj.get("nullField"));
    }

    @Test
    public void testTraverseFields_ArrayValue() {
        JsonObject jsonObj = new JsonObject();
        Object[] array = new Object[] { 1, 2, 3 };
        jsonObj.put("arrayField", array);
        jsonObj.setTarget(new Sample());

        resolver.traverseFields(jsonObj);

        assertTrue(jsonObj.containsKey("arrayField"));
        Object stored = jsonObj.get("arrayField");
        assertTrue(stored instanceof Object[]);
        assertArrayEquals(array, (Object[]) stored);
    }

    @Test
    public void testTraverseFields_ReferenceResolution() {
        // Create the referenced object (the one that has @id)
        JsonObject referenced = new JsonObject();
        referenced.put("value", "referenced");
        referenced.setTarget("targetValue");
        // Simulate that this object has @id = 100L
        referenced.put("@id", 100L);
        // Store it in the reference tracker
        referenceTracker.putReference(100L, referenced);

        // Create a JsonObject that contains a @ref to the above id
        JsonObject refHolder = new JsonObject();
        refHolder.put("@ref", 100L);

        JsonObject jsonObj = new JsonObject();
        jsonObj.put("refField", refHolder);
        jsonObj.setTarget(new Sample());

        resolver.traverseFields(jsonObj);

        assertTrue(jsonObj.containsKey("refField"));
        Object result = jsonObj.get("refField");
        assertTrue(result instanceof JsonObject);
        JsonObject resultObj = (JsonObject) result;
        // The resolved object should be the same instance we stored in the tracker
        assertSame(referenced, resultObj);
    }

    @Test
    public void testTraverseFields_PrimitiveConversionViaInjector() throws Exception {
        // Set up injector map for Sample class
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("shortField", createInjector("shortField"));
        injectorMap.put("intField", createInjector("intField"));
        readOptions.addInjectorMap(Sample.class, injectorMap);

        JsonObject jsonObj = new JsonObject();
        jsonObj.put("shortField", 10L); // Long that should be converted to Short
        jsonObj.put("intField", new BigDecimal("12345")); // BigDecimal -> Integer
        jsonObj.setTarget(new Sample());

        resolver.traverseFields(jsonObj);

        assertTrue(jsonObj.get("shortField") instanceof Short);
        assertEquals((short)10, jsonObj.get("shortField"));
        assertTrue(jsonObj.get("intField") instanceof Integer);
        assertEquals(12345, jsonObj.get("intField"));
    }

    @Test
    public void testTraverseFields_EmptyStringBecomesNullForNonStringField() throws Exception {
        // Injector for an int field
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("intField", createInjector("intField"));
        readOptions.addInjectorMap(Sample.class, injectorMap);

        JsonObject jsonObj = new JsonObject();
        jsonObj.put("intField", "   "); // whitespace string should become null
        jsonObj.setTarget(new Sample());

        resolver.traverseFields(jsonObj);

        assertTrue(jsonObj.containsKey("intField"));
        assertNull(jsonObj.get("intField"));
    }

    @Test
    public void testReadWithFactoryIfExistsAlwaysReturnsNull() {
        // readWithFactoryIfExists is protected – we can call via reflection
        try {
            java.lang.reflect.Method m = MapResolver.class.getDeclaredMethod("readWithFactoryIfExists", Object.class, Class.class);
            m.setAccessible(true);
            Object result = m.invoke(resolver, new Object(), Object.class);
            assertNull(result);
        } catch (Exception e) {
            fail("Reflection call failed: " + e);
        }
    }

    @Test
    public void testTraverseArrayDelegatesToTraverseCollection() {
        // The traverseArray method simply calls traverseCollection.
        // We'll verify that a collection containing a JsonObject with @ref is resolved correctly.

        // Prepare referenced JsonObject
        JsonObject referenced = new JsonObject();
        referenced.put("@id", 200L);
        referenced.put("num", 42);
        referenceTracker.putReference(200L, referenced);

        // Element that references the above object
        JsonObject element = new JsonObject();
        element.put("@ref", 200L);

        // Build the collection JsonObject (simulating a List)
        JsonObject collection = new JsonObject();
        collection.setJsonArray(new Object[] { element });

        // Run traverseArray (which delegates to traverseCollection)
        resolver.traverseArray(collection);

        // After processing, the array element should be replaced with the referenced JsonObject
        Object[] processed = collection.getJsonArray();
        assertEquals(1, processed.length);
        assertTrue(processed[0] instanceof JsonObject);
        assertSame(referenced, processed[0]);
    }
}
