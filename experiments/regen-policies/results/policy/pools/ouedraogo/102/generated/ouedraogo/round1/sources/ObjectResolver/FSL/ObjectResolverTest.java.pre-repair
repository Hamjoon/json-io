package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.util.TypeUtilities;
import org.junit.Test;

import java.lang.invoke.MethodHandles;
import java.lang.reflect.*;
import java.util.*;

import static org.junit.Assert.*;

public class ObjectResolverTest {

    /* ----------------------------------------------------------------------
     * Helper concrete implementations of the library interfaces required for
     * testing.  They are deliberately simple – they only implement the methods
     * that the tests need.
     * ---------------------------------------------------------------------- */
    private static class SimpleConverter implements Converter {
        @Override
        public boolean isSimpleTypeConversionSupported(Class<?> sourceClass, Class<?> targetClass) {
            // support conversion when targetClass is assignable from sourceClass
            return targetClass.isAssignableFrom(sourceClass);
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            // Simple identity conversion (or primitive wrapper conversion)
            if (source == null) return null;
            if (target.isPrimitive()) {
                // handle primitive wrappers
                if (target == int.class) return (T) Integer.valueOf(((Number) source).intValue());
                if (target == long.class) return (T) Long.valueOf(((Number) source).longValue());
                if (target == boolean.class) return (T) Boolean.valueOf(((Boolean) source));
                if (target == double.class) return (T) Double.valueOf(((Number) source).doubleValue());
                if (target == char.class) return (T) Character.valueOf(((String) source).charAt(0));
                // add others as needed
            }
            return target.cast(source);
        }
    }

    private static class SimpleReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override
        public JsonObject put(Long l, JsonObject o) {
            return map.put(l, o);
        }

        @Override
        public JsonObject get(Long id) {
            return map.get(id);
        }

        @Override
        public JsonObject getOrThrow(Long id) {
            JsonObject o = map.get(id);
            if (o == null) throw new JsonIoException("Missing reference " + id);
            return o;
        }

        @Override
        public void clear() {
            map.clear();
        }

        @Override
        public int size() {
            return map.size();
        }
    }

    private static class SimpleReadOptions implements ReadOptions {
        private final Map<String, Injector> injectorMap;
        private final Map<Class<?>, JsonReader.ClassFactory> factories = new HashMap<>();

        SimpleReadOptions(Map<String, Injector> injectorMap) {
            this.injectorMap = injectorMap;
        }

        void registerFactory(Class<?> cls, JsonReader.ClassFactory factory) {
            factories.put(cls, factory);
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
        @Override public int getMaxDepth() { return 100; }
        @Override public int getLruSize() { return 0; }
        @Override public String getTypeNameAlias(String typeName) { return typeName; }
        @Override public boolean isClassCoerced(Class<?> clazz) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return c; }
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return factories.get(c); }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return injectorMap; }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /* ----------------------------------------------------------------------
     * Concrete subclass exposing the protected constructor of ObjectResolver.
     * ---------------------------------------------------------------------- */
    private static class TestableObjectResolver extends ObjectResolver {
        TestableObjectResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }
    }

    /* ----------------------------------------------------------------------
     * Dummy classes used in the tests.
     * ---------------------------------------------------------------------- */
    public static class DummyPrimitive {
        public int number;
    }

    public static class DummyObject {
        public String text;
    }

    public static class DummyArrayHolder {
        public Object[] items;
    }

    public static class DummyWithReference {
        public DummyObject ref;
    }

    /* ----------------------------------------------------------------------
     * Utility to obtain a ParameterizedType from a field.
     * ---------------------------------------------------------------------- */
    private static Type getFieldGenericType(Class<?> cls, String fieldName) throws Exception {
        Field f = cls.getDeclaredField(fieldName);
        return f.getGenericType();
    }

    /* ----------------------------------------------------------------------
     * Test: assignField should inject default primitive value when RHS is null.
     * ---------------------------------------------------------------------- */
    @Test
    public void testAssignField_PrimitiveNull() throws Exception {
        // Prepare target object and injector for field "number"
        DummyPrimitive target = new DummyPrimitive();
        Field field = DummyPrimitive.class.getField("number");
        Injector injector = Injector.create(field, "number");
        Map<String, Injector> map = new HashMap<>();
        map.put("number", injector);
        SimpleReadOptions readOptions = new SimpleReadOptions(map);
        TestableObjectResolver resolver = new TestableObjectResolver(readOptions,
                new SimpleReferenceTracker(),
                new SimpleConverter());

        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(target);
        jsonObj.put("number", null); // RHS is null

        resolver.assignField(jsonObj, injector, null);
        assertEquals(0, target.number); // default int value
    }

    /* ----------------------------------------------------------------------
     * Test: assignField should inject null for non‑primitive when RHS is null.
     * ---------------------------------------------------------------------- */
    @Test
    public void testAssignField_NonPrimitiveNull() throws Exception {
        DummyObject target = new DummyObject();
        Field field = DummyObject.class.getField("text");
        Injector injector = Injector.create(field, "text");
        Map<String, Injector> map = new HashMap<>();
        map.put("text", injector);
        SimpleReadOptions readOptions = new SimpleReadOptions(map);
        TestableObjectResolver resolver = new TestableObjectResolver(readOptions,
                new SimpleReferenceTracker(),
                new SimpleConverter());

        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(target);
        resolver.assignField(jsonObj, injector, null);
        assertNull(target.text);
    }

    /* ----------------------------------------------------------------------
     * Test: assignField should wrap a plain Java array into a JsonObject and
     * create an instance of the array field.
     * ---------------------------------------------------------------------- */
    @Test
    public void testAssignField_ArrayWrapping() throws Exception {
        DummyArrayHolder target = new DummyArrayHolder();
        Field field = DummyArrayHolder.class.getField("items");
        Injector injector = Injector.create(field, "items");
        Map<String, Injector> map = new HashMap<>();
        map.put("items", injector);
        SimpleReadOptions readOptions = new SimpleReadOptions(map);
        TestableObjectResolver resolver = new TestableObjectResolver(readOptions,
                new SimpleReferenceTracker(),
                new SimpleConverter());

        Object[] sourceArray = new Object[] { "a", "b" };
        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(target);
        resolver.assignField(jsonObj, injector, sourceArray);

        assertNotNull(target.items);
        assertArrayEquals(sourceArray, target.items);
    }

    /* ----------------------------------------------------------------------
     * Test: assignField should resolve a reference (@ref) to another JsonObject.
     * ---------------------------------------------------------------------- */
    @Test
    public void testAssignField_ReferenceResolution() throws Exception {
        // Create the referenced object
        DummyObject referenced = new DummyObject();
        referenced.text = "hello";

        JsonObject refJson = new JsonObject();
        refJson.setTarget(referenced);
        refJson.setReferenceId(1L); // simulate @ref id

        // Register reference in tracker
        SimpleReferenceTracker tracker = new SimpleReferenceTracker();
        tracker.put(1L, refJson);

        // Target holder
        DummyWithReference target = new DummyWithReference();
        Field field = DummyWithReference.class.getField("ref");
        Injector injector = Injector.create(field, "ref");
        Map<String, Injector> map = new HashMap<>();
        map.put("ref", injector);
        SimpleReadOptions readOptions = new SimpleReadOptions(map);
        TestableObjectResolver resolver = new TestableObjectResolver(readOptions, tracker, new SimpleConverter());

        // JsonObject that contains a reference to the above id
        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(target);
        JsonObject rhs = new JsonObject();
        rhs.setReferenceId(1L);
        resolver.assignField(jsonObj, injector, rhs);

        assertNotNull(target.ref);
        assertEquals("hello", target.ref.text);
    }

    /* ----------------------------------------------------------------------
     * Test: traverseCollection populates a List with mixed elements.
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseCollection_MixedElements() throws Exception {
        // Prepare a JsonObject that represents a List<String>
        JsonObject jsonObj = new JsonObject();
        List<String> targetList = new ArrayList<>();
        jsonObj.setTarget(targetList);
        jsonObj.setItems(new Object[] { "one", "two", "three" });

        // Set the generic type List<String> via a dummy field
        class Dummy { List<String> list; }
        Type genericType = getFieldGenericType(Dummy.class, "list");
        jsonObj.setType(genericType);

        SimpleReadOptions readOptions = new SimpleReadOptions(Collections.emptyMap());
        TestableObjectResolver resolver = new TestableObjectResolver(readOptions,
                new SimpleReferenceTracker(),
                new SimpleConverter());

        resolver.traverseCollection(jsonObj);

        assertEquals(3, targetList.size());
        assertEquals("one", targetList.get(0));
        assertEquals("two", targetList.get(1));
        assertEquals("three", targetList.get(2));
    }

    /* ----------------------------------------------------------------------
     * Test: traverseArray with a simple Integer[] array.
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseArray_SimpleIntegerArray() throws Exception {
        Integer[] array = new Integer[3];
        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(array);
        jsonObj.setItems(new Object[] { 10, 20, 30 });
        jsonObj.setType(Integer[].class);

        SimpleReadOptions readOptions = new SimpleReadOptions(Collections.emptyMap());
        TestableObjectResolver resolver = new TestableObjectResolver(readOptions,
                new SimpleReferenceTracker(),
                new SimpleConverter());

        resolver.traverseArray(jsonObj);

        assertArrayEquals(new Integer[]{10,20,30}, array);
    }

    /* ----------------------------------------------------------------------
     * Test: readWithFactoryIfExists uses a custom ClassFactory.
     * ---------------------------------------------------------------------- */
    @Test
    public void testReadWithFactoryIfExists_CustomFactory() throws Exception {
        // Custom class we want to instantiate via a factory
        class FactoryCreated {
            public String value = "created";
        }

        // ClassFactory that simply returns a new instance
        JsonReader.ClassFactory factory = (json, resolver) -> new FactoryCreated();

        // Prepare ReadOptions that returns this factory for FactoryCreated.class
        SimpleReadOptions readOptions = new SimpleReadOptions(Collections.emptyMap());
        readOptions.registerFactory(FactoryCreated.class, factory);

        TestableObjectResolver resolver = new TestableObjectResolver(readOptions,
                new SimpleReferenceTracker(),
                new SimpleConverter());

        JsonObject jsonObj = new JsonObject();
        jsonObj.setType(FactoryCreated.class); // no target yet

        Object result = resolver.readWithFactoryIfExists(jsonObj, FactoryCreated.class);
        assertNotNull(result);
        assertTrue(result instanceof FactoryCreated);
        assertEquals("created", ((FactoryCreated) result).value);
    }

    /* ----------------------------------------------------------------------
     * Test: resolveArray creates a collection when the suggested type is a
     * List<String>.
     * ---------------------------------------------------------------------- */
    @Test
    public void testResolveArray_WithCollectionType() throws Exception {
        // Dummy generic type List<String>
        class Dummy { List<String> strings; }
        Type genericType = getFieldGenericType(Dummy.class, "strings");

        List<Object> source = new ArrayList<>();
        source.add("alpha");
        source.add("beta");

        SimpleReadOptions readOptions = new SimpleReadOptions(Collections.emptyMap());
        TestableObjectResolver resolver = new TestableObjectResolver(readOptions,
                new SimpleReferenceTracker(),
                new SimpleConverter());

        Object result = resolver.resolveArray(genericType, source);
        assertTrue(result instanceof JsonObject);
        JsonObject jsonResult = (JsonObject) result;

        // The target should be a List (ArrayList) containing the same items
        assertTrue(jsonResult.getTarget() instanceof List);
        List<?> list = (List<?>) jsonResult.getTarget();
        assertEquals(2, list.size());
        assertEquals("alpha", list.get(0));
        assertEquals("beta", list.get(1));
    }

    /* ----------------------------------------------------------------------
     * Test: resolveArray creates a plain Object[] when no type hint is given.
     * ---------------------------------------------------------------------- */
    @Test
    public void testResolveArray_NoSuggestedType() {
        List<Object> source = Arrays.asList(1, 2, 3);
        SimpleReadOptions readOptions = new SimpleReadOptions(Collections.emptyMap());
        TestableObjectResolver resolver = new TestableObjectResolver(readOptions,
                new SimpleReferenceTracker(),
                new SimpleConverter());

        Object result = resolver.resolveArray(null, source);
        assertTrue(result instanceof Object[]);
        assertArrayEquals(new Object[]{1,2,3}, (Object[]) result);
    }
}
