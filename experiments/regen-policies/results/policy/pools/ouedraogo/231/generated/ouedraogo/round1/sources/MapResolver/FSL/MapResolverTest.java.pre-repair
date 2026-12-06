package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.*;
import static org.junit.Assert.*;

public class MapResolverTest {

    /* ----------------------------------------------------------------------
     * Simple stub implementations of the library interfaces used by MapResolver
     * ---------------------------------------------------------------------- */

    /** Minimal ReadOptions implementation – only the methods used by the tests are
     *  implemented. All other methods return harmless defaults. */
    private static class SimpleReadOptions implements ReadOptions {
        private final Map<String, Injector> injectorMap;

        SimpleReadOptions(Map<String, Injector> injectorMap) {
            this.injectorMap = injectorMap;
        }

        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> c) {
            return injectorMap;
        }

        @Override public boolean isNonReferenceableClass(Class<?> clazz) {
            // For the purpose of the tests we treat every class as referenceable.
            return false;
        }

        // ------------------------------------------------------------------
        // The remaining methods are not needed for the current test suite.
        // They are implemented with harmless defaults.
        // ------------------------------------------------------------------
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
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return true; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** Minimal ReferenceTracker – just a map of id → JsonObject. */
    private static class SimpleReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) {
            JsonObject o = map.get(id);
            if (o == null) {
                throw new IllegalArgumentException("No reference for id " + id);
            }
            return o;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Very small Converter – only supports a handful of primitive conversions
     *  needed by the test cases. */
    private static class SimpleConverter implements Converter {
        @Override public boolean isConversionSupportedFor(Class<?> src, Class<?> target) {
            if (src == Long.class && target == Integer.class) return true;
            if (src == String.class && target == Integer.class) return true;
            if (src == Long.class && target == Long.class) return true;
            if (src == Integer.class && target == Integer.class) return true;
            if (src == String.class && target == String.class) return true;
            return false;
        }

        @Override public <T> T convert(Object source, Class<T> target) {
            if (source == null) return null;
            if (target == Integer.class) {
                if (source instanceof Long) return target.cast(((Long) source).intValue());
                if (source instanceof String) return target.cast(Integer.valueOf((String) source));
            }
            if (target == Long.class && source instanceof Long) {
                return target.cast(source);
            }
            if (target == String.class && source instanceof String) {
                return target.cast(source);
            }
            // Fallback – just cast
            return target.cast(source);
        }

        // ------------------------------------------------------------------
        // Remaining methods of Converter are not required for our tests.
        // ------------------------------------------------------------------
        @Override public <T> T convert(Object source, Type target) { return convert(source, (Class<T>) target); }
        @Override public <T> T convert(Object source, Class<T> target, ConverterOptions options) { return convert(source, target); }
        @Override public boolean isConversionSupportedFor(Object source, Type target) { return isConversionSupportedFor(source.getClass(), (Class<?>) target); }
        @Override public <T> T convert(Object source, Type target, ConverterOptions options) { return convert(source, (Class<T>) target); }
        @Override public ConverterOptions getOptions() { return null; }
    }

    /* ----------------------------------------------------------------------
     * TestableMapResolver – a thin subclass exposing a public constructor and
     *   overriding push() so we can capture objects that would be pushed onto
     *   the resolver stack.
     * ---------------------------------------------------------------------- */
    private static class TestableMapResolver extends MapResolver {
        private final List<JsonObject> pushed = new ArrayList<>();

        TestableMapResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override
        public void push(JsonObject jsonObject) {
            pushed.add(jsonObject);
        }

        List<JsonObject> getPushed() {
            return pushed;
        }
    }

    /* ----------------------------------------------------------------------
     * Helper method – creates an Injector for a given field name and type.
     * ---------------------------------------------------------------------- */
    private static Injector makeInjector(String fieldName, Class<?> fieldType) throws NoSuchFieldException {
        class Dummy {
            public Object dummy;
        }
        Field f = Dummy.class.getDeclaredField("dummy");
        // Change the field's type via reflection is not possible; instead we create a
        // synthetic field using a subclass that declares the field with the required type.
        // For test purposes the Injector only needs to expose getType().
        // We'll create a tiny subclass of Injector that overrides getType().
        return new Injector(f, null, fieldName, fieldName) {
            @Override public Class<?> getType() { return fieldType; }
        };
    }

    /* ----------------------------------------------------------------------
     * 1. traverseFields – null RHS handling
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseFields_NullValue() throws Exception {
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("key", null);

        TestableMapResolver resolver = new TestableMapResolver(new SimpleReadOptions(Collections.emptyMap()),
                new SimpleReferenceTracker(),
                new SimpleConverter());

        resolver.traverseFields(jsonObj);
        assertNull("Null value should stay null after traversal", jsonObj.get("key"));
    }

    /* ----------------------------------------------------------------------
     * 2. traverseFields – array RHS handling (push should be called)
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseFields_ArrayValue() throws Exception {
        JsonObject jsonObj = new JsonObject();
        Object[] array = new Object[] { "a", "b" };
        jsonObj.put("arr", array);

        TestableMapResolver resolver = new TestableMapResolver(new SimpleReadOptions(Collections.emptyMap()),
                new SimpleReferenceTracker(),
                new SimpleConverter());

        resolver.traverseFields(jsonObj);
        assertArrayEquals("Array should be stored unchanged", array, (Object[]) jsonObj.get("arr"));
        assertEquals("One JsonObject should have been pushed for the array", 1, resolver.getPushed().size());
        assertTrue("Pushed object must be a JsonObject", resolver.getPushed().get(0) instanceof JsonObject);
    }

    /* ----------------------------------------------------------------------
     * 3. traverseFields – @ref handling (reference substitution)
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseFields_ReferenceResolution() throws Exception {
        // The referenced object (the target of @ref)
        JsonObject target = new JsonObject();
        target.put("value", "real");

        // Simulate a JsonObject that contains a @ref to id 42
        JsonObject refHolder = new JsonObject();
        refHolder.put("@ref", 42L);   // @ref key
        // The resolver's ReferenceTracker must know about id 42 → target
        SimpleReferenceTracker tracker = new SimpleReferenceTracker();
        tracker.put(42L, target);

        JsonObject parent = new JsonObject();
        parent.put("field", refHolder);

        TestableMapResolver resolver = new TestableMapResolver(new SimpleReadOptions(Collections.emptyMap()),
                tracker,
                new SimpleConverter());

        resolver.traverseFields(parent);
        Object resolved = parent.get("field");
        assertSame("Field should be replaced with the referenced JsonObject", target, resolved);
    }

    /* ----------------------------------------------------------------------
     * 4. traverseFields – injector conversion (Long → Integer)
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseFields_InjectorConversion() throws Exception {
        // Field named "num" of type Integer
        Injector intInjector = makeInjector("num", Integer.class);
        Map<String, Injector> injMap = new HashMap<>();
        injMap.put("num", intInjector);

        JsonObject jsonObj = new JsonObject();
        jsonObj.put("num", 7L);   // raw JSON long

        TestableMapResolver resolver = new TestableMapResolver(new SimpleReadOptions(injMap),
                new SimpleReferenceTracker(),
                new SimpleConverter());

        resolver.traverseFields(jsonObj);
        Object after = jsonObj.get("num");
        assertTrue("Converted value should be an Integer", after instanceof Integer);
        assertEquals(7, ((Integer) after).intValue());
    }

    /* ----------------------------------------------------------------------
     * 5. traverseFields – empty string to null for non‑String field
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseFields_EmptyStringBecomesNull() throws Exception {
        Injector intInjector = makeInjector("num", Integer.class);
        Map<String, Injector> injMap = new HashMap<>();
        injMap.put("num", intInjector);

        JsonObject jsonObj = new JsonObject();
        jsonObj.put("num", "   ");   // whitespace-only string

        TestableMapResolver resolver = new TestableMapResolver(new SimpleReadOptions(injMap),
                new SimpleReferenceTracker(),
                new SimpleConverter());

        resolver.traverseFields(jsonObj);
        assertNull("Whitespace string should be converted to null for non‑String field", jsonObj.get("num"));
    }

    /* ----------------------------------------------------------------------
     * 6. traverseArray – simple conversion inside a target array
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseArray_SimpleConversion() throws Exception {
        // Target array of Integer (component type Integer)
        Integer[] targetArray = new Integer[2];
        JsonObject jsonArray = new JsonObject();
        jsonArray.setTarget(targetArray);
        jsonArray.setItems(new Object[] { 10L, 20L }); // raw longs

        TestableMapResolver resolver = new TestableMapResolver(new SimpleReadOptions(Collections.emptyMap()),
                new SimpleReferenceTracker(),
                new SimpleConverter());

        resolver.traverseArray(jsonArray);
        assertArrayEquals(new Integer[] {10, 20}, targetArray);
    }

    /* ----------------------------------------------------------------------
     * 7. traverseArray – nested raw array handling via handleNestedArray()
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverseArray_NestedRawArray() throws Exception {
        // Parent target: Object[] with space for a nested array
        Object[] parent = new Object[1];
        JsonObject jsonArray = new JsonObject();
        jsonArray.setTarget(parent);
        // Element is a raw int[] which should be wrapped into a JsonObject and pushed
        int[] nestedRaw = new int[] {1, 2, 3};
        jsonArray.setItems(new Object[] { nestedRaw });

        TestableMapResolver resolver = new TestableMapResolver(new SimpleReadOptions(Collections.emptyMap()),
                new SimpleReferenceTracker(),
                new SimpleConverter());

        resolver.traverseArray(jsonArray);
        // After traversal the parent[0] should be an Object[] (the created array)
        assertTrue(parent[0] instanceof Object[]);
        assertArrayEquals(new Object[] {1, 2, 3}, (Object[]) parent[0]);
        // The nested JsonObject must have been pushed for further processing
        assertEquals(1, resolver.getPushed().size());
        assertTrue(resolver.getPushed().get(0) instanceof JsonObject);
    }

    /* ----------------------------------------------------------------------
     * 8. resolveArray – null suggested type returns a plain Object[]
     * ---------------------------------------------------------------------- */
    @Test
    public void testResolveArray_NullSuggestedType() throws Exception {
        TestableMapResolver resolver = new TestableMapResolver(new SimpleReadOptions(Collections.emptyMap()),
                new SimpleReferenceTracker(),
                new SimpleConverter());

        List<Object> list = Arrays.asList("a", "b", "c");
        Object result = resolver.resolveArray(null, list);
        assertTrue("Result should be an Object[] when suggested type is null", result instanceof Object[]);
        assertArrayEquals(new Object[] {"a", "b", "c"}, (Object[]) result);
    }

    /* ----------------------------------------------------------------------
     * 9. resolveArray – collection type (ArrayList) creates a collection instance
     * ---------------------------------------------------------------------- */
    @Test
    public void testResolveArray_CollectionType() throws Exception {
        TestableMapResolver resolver = new TestableMapResolver(new SimpleReadOptions(Collections.emptyMap()),
                new SimpleReferenceTracker(),
                new SimpleConverter());

        List<Object> list = Arrays.asList(1, 2, 3);
        // Use java.util.ArrayList as the suggested generic type
        Type suggested = ArrayList.class;
        Object result = resolver.resolveArray(suggested, list);
        assertTrue("Result should be a JsonObject when collection type is suggested", result instanceof JsonObject);
        JsonObject jsonObj = (JsonObject) result;
        assertTrue("Target of JsonObject should be a Collection instance", jsonObj.getTarget() instanceof Collection);
        Collection<?> coll = (Collection<?>) jsonObj.getTarget();
        assertEquals(Arrays.asList(1, 2, 3), new ArrayList<>(coll));
    }

    /* ----------------------------------------------------------------------
     * 10. resolveArray – array type (String[]) creates a typed array
     * ---------------------------------------------------------------------- */
    @Test
    public void testResolveArray_ArrayType() throws Exception {
        TestableMapResolver resolver = new TestableMapResolver(new SimpleReadOptions(Collections.emptyMap()),
                new SimpleReferenceTracker(),
                new SimpleConverter());

        List<Object> list = Arrays.asList("x", "y");
        Type suggested = String[].class;
        Object result = resolver.resolveArray(suggested, list);
        assertTrue("Result should be a JsonObject when array type is suggested", result instanceof JsonObject);
        JsonObject jsonObj = (JsonObject) result;
        assertTrue("Target should be a String[]", jsonObj.getTarget() instanceof String[]);
        assertArrayEquals(new String[] {"x", "y"}, (String[]) jsonObj.getTarget());
    }
}
