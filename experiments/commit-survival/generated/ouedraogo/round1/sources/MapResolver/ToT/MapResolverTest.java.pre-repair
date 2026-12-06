package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

import static org.junit.Assert.*;

public class MapResolverTest {

    /** -----------------------------------------------------------------------
     *  Helper stub implementations needed for the tests
     *  ---------------------------------------------------------------------*/

    /** Minimal ReadOptions implementation – only the methods used by MapResolver
     *  are implemented. All other methods return safe defaults. */
    private static class StubReadOptions implements ReadOptions {
        private final Map<String, Injector> injectorMap;

        StubReadOptions(Map<String, Injector> injectorMap) {
            this.injectorMap = injectorMap;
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
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return true; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) {
            return injectorMap != null ? injectorMap : Collections.emptyMap();
        }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** Very small ReferenceTracker that only stores/retrieves JsonObject by id. */
    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(JsonObject jObj) { return null; }
        @Override public JsonObject get(Long l) { return map.get(l); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Simple Converter that can handle a few primitive conversions and
     *  reports conversion support for Map → targetClass when targetClass is
     *  assignable from Map. */
    private static class StubConverter extends Converter {
        @Override
        public Object convert(Object source, Class<?> target) {
            if (source == null) return null;
            // Primitive wrappers
            if (target == Short.class || target == short.class) {
                if (source instanceof Number) return ((Number) source).shortValue();
            }
            if (target == Integer.class || target == int.class) {
                if (source instanceof Number) return ((Number) source).intValue();
            }
            if (target == Long.class || target == long.class) {
                if (source instanceof Number) return ((Number) source).longValue();
            }
            if (target == BigDecimal.class && source instanceof Number) {
                return BigDecimal.valueOf(((Number) source).doubleValue());
            }
            if (target == BigInteger.class && source instanceof Number) {
                return BigInteger.valueOf(((Number) source).longValue());
            }
            if (target == Date.class && source instanceof Number) {
                return new Date(((Number) source).longValue());
            }
            // If source is already assignable, just return it
            if (target.isAssignableFrom(source.getClass())) {
                return source;
            }
            // Fallback – return source unchanged
            return source;
        }

        public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
            // In the tests we only need to claim support for Map → targetClass
            return Map.class.isAssignableFrom(source) && target != null;
        }
    }

    /** Concrete subclass exposing the protected constructor and methods. */
    private static class TestableMapResolver extends MapResolver {
        TestableMapResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            super.assignField(jsonObj, injector, rhs);
        }

        @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return super.readWithFactoryIfExists(o, compType);
        }

        @Override protected void traverseCollection(JsonObject jsonObj) {
            super.traverseCollection(jsonObj);
        }

        @Override protected void traverseArray(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }

        @Override public void traverseFields(JsonObject jsonObj) {
            super.traverseFields(jsonObj);
        }
    }

    /** -----------------------------------------------------------------------
     *  Test data classes used for Injector creation
     *  ---------------------------------------------------------------------*/

    private static class PrimitiveHolder {
        public short shortField;
    }

    private static class DummyTarget {
        // No fields – used only as a placeholder for getTarget()
    }

    /** -----------------------------------------------------------------------
     *  1. traverseFields – primitive conversion, @ref resolution and non‑referenceable handling
     *  ---------------------------------------------------------------------*/
    @Test
    public void testTraverseFields_PrimitiveConversionAndReferenceResolution() throws Exception {
        // ---- Prepare Injector for the short field ----
        Field shortField = PrimitiveHolder.class.getDeclaredField("shortField");
        Injector shortInjector = Injector.create(shortField, "shortField");
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("shortField", shortInjector);

        // ---- Stub infrastructure ----
        StubReadOptions readOptions = new StubReadOptions(injectorMap);
        StubReferenceTracker tracker = new StubReferenceTracker();
        StubConverter converter = new StubConverter();

        TestableMapResolver resolver = new TestableMapResolver(readOptions, tracker, converter);

        // ---- Build JsonObjects ----
        // Object that will be referenced
        JsonObject referenced = new JsonObject();
        referenced.put("@id", 100L);
        referenced.put("value", "referenced");
        // Store it in the reference tracker
        tracker.put(100L, referenced);

        // Object that contains a @ref to the above object
        JsonObject withRef = new JsonObject();
        withRef.put("@ref", 100L);

        // Root JsonObject that simulates a POJO with a primitive field and a reference field
        JsonObject root = new JsonObject();
        root.setTarget(new DummyTarget()); // non‑null target so injectorMap is consulted
        root.put("shortField", 12345L); // long that should become short via injector
        root.put("refField", withRef);   // reference that should be resolved

        // ---- Execute ----
        resolver.traverseFields(root);

        // ---- Verify primitive conversion ----
        Object shortVal = root.get("shortField");
        assertTrue("Converted value should be a Short", shortVal instanceof Short);
        assertEquals((short)12345, ((Short) shortVal).shortValue());

        // ---- Verify reference resolution ----
        Object refVal = root.get("refField");
        assertTrue("Reference should be resolved to the original JsonObject", refVal instanceof JsonObject);
        JsonObject resolved = (JsonObject) refVal;
        assertEquals("referenced", resolved.get("value"));
        // The target of the root JsonObject should be cleared after traversal
        assertNull(root.getTarget());
    }

    /** -----------------------------------------------------------------------
     *  2. traverseCollection – conversion of map entries and reference handling inside collections
     *  ---------------------------------------------------------------------*/
    @Test
    public void testTraverseCollection_ConversionAndReferenceInsideCollection() {
        StubReadOptions readOptions = new StubReadOptions(Collections.emptyMap());
        StubReferenceTracker tracker = new StubReferenceTracker();
        StubConverter converter = new StubConverter();

        TestableMapResolver resolver = new TestableMapResolver(readOptions, tracker, converter);

        // Create a JsonObject that pretends to be a map that can be converted to HashMap
        JsonObject convertible = new JsonObject();
        convertible.put("a", 1);
        convertible.put("b", 2);
        convertible.setJavaType(HashMap.class); // setJavaType is not part of the public API but we can use reflection
        // Since JsonObject does not expose setJavaType, we use reflection to set the private field
        try {
            java.lang.reflect.Field javaTypeField = JsonObject.class.getDeclaredField("javaType");
            javaTypeField.setAccessible(true);
            javaTypeField.set(convertible, HashMap.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Create a referenced JsonObject
        JsonObject referenced = new JsonObject();
        referenced.put("@id", 200L);
        referenced.put("x", "y");
        referenced.setJavaType(ArrayList.class);
        try {
            java.lang.reflect.Field javaTypeField = JsonObject.class.getDeclaredField("javaType");
            javaTypeField.setAccessible(true);
            javaTypeField.set(referenced, ArrayList.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        tracker.put(200L, referenced);

        // JsonObject that holds a @ref to the above object
        JsonObject refHolder = new JsonObject();
        refHolder.put("@ref", 200L);

        // Assemble collection array
        Object[] array = new Object[] { convertible, refHolder };
        JsonObject collection = new JsonObject();
        collection.setJsonArray(array);

        // Execute
        resolver.traverseCollection(collection);

        // Verify that the first element was converted to a HashMap
        Object first = collection.getJsonArray()[0];
        assertTrue("First element should be a converted HashMap", first instanceof HashMap);
        Map<?,?> map = (Map<?,?>) first;
        assertEquals(2, map.size());
        assertEquals(1, map.get("a"));
        assertEquals(2, map.get("b"));

        // Verify that the second element was resolved to the referenced JsonObject's target (which is null because we didn't set a target)
        Object second = collection.getJsonArray()[1];
        assertTrue("Second element should be the referenced JsonObject itself (no conversion)", second instanceof JsonObject);
        JsonObject resolvedRef = (JsonObject) second;
        assertEquals("y", resolvedRef.get("x"));
        // Ensure collection is marked finished
        assertTrue(collection.isFinished());
    }

    /** -----------------------------------------------------------------------
     *  3. traverseArray – should delegate to traverseCollection
     *  ---------------------------------------------------------------------*/
    @Test
    public void testTraverseArray_DelegatesToTraverseCollection() {
        StubReadOptions ro = new StubReadOptions(Collections.emptyMap());
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestableMapResolver resolver = new TestableMapResolver(ro, rt, cv);

        // Build a collection that will be processed by traverseCollection
        JsonObject inner = new JsonObject();
        inner.put("num", 42);
        inner.setJavaType(HashMap.class);
        try {
            java.lang.reflect.Field f = JsonObject.class.getDeclaredField("javaType");
            f.setAccessible(true);
            f.set(inner, HashMap.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        JsonObject arrayHolder = new JsonObject();
        arrayHolder.setJsonArray(new Object[] { inner });

        // Call traverseArray (which just forwards)
        resolver.traverseArray(arrayHolder);

        // After traversal the inner element should be converted to a Map
        Object[] result = arrayHolder.getJsonArray();
        assertEquals(1, result.length);
        assertTrue(result[0] instanceof Map);
        Map<?,?> map = (Map<?,?>) result[0];
        assertEquals(42, map.get("num"));
    }

    /** -----------------------------------------------------------------------
     *  4. readWithFactoryIfExists – always returns null for maps
     *  ---------------------------------------------------------------------*/
    @Test
    public void testReadWithFactoryIfExists_ReturnsNull() {
        TestableMapResolver resolver = new TestableMapResolver(null, null, null);
        Object result = resolver.readWithFactoryIfExists(new HashMap<>(), Map.class);
        assertNull("readWithFactoryIfExists must always return null for maps", result);
    }

    /** -----------------------------------------------------------------------
     *  5. assignField – no‑op implementation must not throw
     *  ---------------------------------------------------------------------*/
    @Test
    public void testAssignField_DoesNothing() {
        TestableMapResolver resolver = new TestableMapResolver(null, null, null);
        JsonObject dummy = new JsonObject();
        Injector injector = null; // not used
        resolver.assignField(dummy, injector, "anyValue");
        // No exception means success; also ensure dummy unchanged
        assertTrue(dummy.isEmpty());
    }
}
