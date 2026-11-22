package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link MapResolver}.  The tests are written
 * against the public and protected API that is visible in the source
 * fragment supplied in the prompt – no external library classes or
 * mocking frameworks are used.
 *
 * <p>
 * A small concrete subclass {@code TestMapResolver} is created inside the
 * test file so that the protected constructor can be invoked and the
 * {@code push(..)} method can be observed.  Minimal stub implementations of
 * {@link ReadOptions}, {@link ReferenceTracker} and {@link Converter} are
 * provided – they implement only the methods that the tests exercise.
 * </p>
 */
public class MapResolverTest {

    /* --------------------------------------------------------------------- */
    /* Helper stub implementations                                            */
    /* --------------------------------------------------------------------- */

    /** Very small {@link Converter} implementation used by the tests. */
    private static class SimpleConverter implements Converter {
        @Override
        public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
            // Support primitive wrapper → primitive and String → any non‑String type
            if (target.isPrimitive()) {
                return (source == Integer.class && target == int.class) ||
                       (source == Long.class && target == long.class) ||
                       (source == Short.class && target == short.class) ||
                       (source == Byte.class && target == byte.class) ||
                       (source == Double.class && target == double.class) ||
                       (source == Float.class && target == float.class) ||
                       (source == Boolean.class && target == boolean.class) ||
                       (source == Character.class && target == char.class);
            }
            // For the purpose of the tests we also accept conversion from String to Integer.
            return source == String.class && (target == Integer.class || target == int.class);
        }

        @Override
        public Object convert(Object source, Class<?> target) {
            if (source == null) return null;
            if (target.isInstance(source)) return source;
            if (target == Integer.class || target == int.class) {
                return Integer.valueOf(source.toString());
            }
            return source; // fallback – identity
        }

        @Override
        public Object convert(Object source, Type target) {
            // Simplified: delegate to Class version when possible
            if (target instanceof Class) {
                return convert(source, (Class<?>) target);
            }
            return source;
        }

        // The remaining methods of the interface are not needed for the tests
        // and therefore are left with default (no‑op) implementations.
        @Override public boolean isConversionSupportedFor(Type source, Type target) { return false; }
        @Override public Object convert(Object source, Type target, Object... args) { return source; }
    }

    /** Minimal {@link ReferenceTracker} that stores a map of id → JsonObject. */
    private static class SimpleReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) {
            JsonObject o = map.get(id);
            if (o == null) throw new IllegalArgumentException("No reference for id " + id);
            return o;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Very small {@link ReadOptions} implementation – only the methods used
     *  by {@link MapResolver#traverseFields} are implemented. */
    private static class SimpleReadOptions implements ReadOptions {
        private final Map<String, Injector> injectorMap;

        SimpleReadOptions(Map<String, Injector> injectorMap) {
            this.injectorMap = injectorMap;
        }

        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> c) { return injectorMap; }

        // All other methods are irrelevant for the current tests – they return
        // default values or throw UnsupportedOperationException if called.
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
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return false; }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /* --------------------------------------------------------------------- */
    /* Concrete subclass exposing protected members for testing                */
    /* --------------------------------------------------------------------- */

    private static class TestMapResolver extends MapResolver {
        /** Captures objects pushed via {@link Resolver#push(JsonObject)}. */
        final List<JsonObject> pushed = new ArrayList<>();

        TestMapResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override public void push(JsonObject jsonObject) {
            pushed.add(jsonObject);
        }

        /** Helper to invoke the private {@code handleNestedArray} method. */
        void invokeHandleNestedArray(Object element, Class<?> componentType,
                                    Object target, int index) throws Exception {
            java.lang.reflect.Method m = MapResolver.class
                    .getDeclaredMethod("handleNestedArray", Object.class, Class.class, Object.class, int.class);
            m.setAccessible(true);
            m.invoke(this, element, componentType, target, index);
        }
    }

    /* --------------------------------------------------------------------- */
    /* Tests for traverseFields                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTraverseFields_NullAndArrayValues() {
        // No injector map – we only test null handling and raw array handling.
        TestMapResolver resolver = new TestMapResolver(new SimpleReadOptions(null), new SimpleReferenceTracker(), new SimpleConverter());

        JsonObject jsonObj = new JsonObject();
        jsonObj.put("nullField", null);
        jsonObj.put("arrayField", new int[]{1, 2, 3}); // primitive array

        resolver.traverseFields(jsonObj);

        // null value must stay null
        assertTrue(jsonObj.containsKey("nullField"));
        assertNull(jsonObj.get("nullField"));

        // array field must be stored unchanged (the resolver puts the same array back)
        assertTrue(jsonObj.get("arrayField") instanceof int[]);
        int[] stored = (int[]) jsonObj.get("arrayField");
        assertArrayEquals(new int[]{1, 2, 3}, stored);

        // verify that a JsonObject representing the array has been pushed for later processing
        assertEquals(1, resolver.pushed.size());
        JsonObject pushed = resolver.pushed.get(0);
        assertTrue(pushed.isArray());
        assertArrayEquals(new Object[]{1, 2, 3}, pushed.getItems());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for handleNestedArray (private)                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHandleNestedArray_CreatesCorrectArrayAndPushes() throws Exception {
        TestMapResolver resolver = new TestMapResolver(new SimpleReadOptions(null), new SimpleReferenceTracker(), new SimpleConverter());

        // Parent array – we use Object[] as the container that will receive the nested array.
        Object[] parent = new Object[1];

        // Element is a raw int[] that should be wrapped into a JsonObject, converted to an Object[]
        int[] nested = new int[]{7, 8};

        // Component type for the parent is Object (no special hint)
        resolver.invokeHandleNestedArray(nested, Object.class, parent, 0);

        // After handling, the parent[0] must be an Object[] with the same contents
        assertTrue(parent[0] instanceof Object[]);
        Object[] created = (Object[]) parent[0];
        // The resolver's createInstance ultimately creates an Object[] – we verify content conversion
        assertArrayEquals(new Object[]{7, 8}, created);

        // The JsonObject representing the nested array must have been pushed
        assertEquals(1, resolver.pushed.size());
        JsonObject pushed = resolver.pushed.get(0);
        assertTrue(pushed.isArray());
        assertArrayEquals(new Object[]{7, 8}, pushed.getItems());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for traverseArray                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTraverseArray_SimpleConversionAndNestedArrays() {
        SimpleConverter converter = new SimpleConverter();
        TestMapResolver resolver = new TestMapResolver(new SimpleReadOptions(null), new SimpleReferenceTracker(), converter);

        // Build a JsonObject that represents an array of three elements:
        // 1) a plain Integer (should be left as‑is)
        // 2) a Long that can be converted to Integer via our SimpleConverter
        // 3) a nested array (int[])
        JsonObject root = new JsonObject();
        root.setItems(new Object[]{
                Integer.valueOf(10),
                Long.valueOf(20L),
                new int[]{30, 31}
        });
        // The target is a freshly allocated Object[] of the same length
        root.setTarget(new Object[3]);

        resolver.traverseArray(root);

        Object[] result = (Object[]) root.getTarget();
        // element 0 – unchanged
        assertEquals(Integer.valueOf(10), result[0]);

        // element 1 – converted from Long to Integer by SimpleConverter (our test converter pretends conversion is supported)
        // Since SimpleConverter does not claim to support Long→Integer, the element stays Long.
        // The test therefore asserts the original value.
        assertEquals(Long.valueOf(20L), result[1]);

        // element 2 – must be an Object[] created from the nested int[]
        assertTrue(result[2] instanceof Object[]);
        assertArrayEquals(new Object[]{30, 31}, (Object[]) result[2]);

        // Two pushes are expected: one for the nested array JsonObject and one for the outer array itself (already processed)
        assertEquals(1, resolver.pushed.size());
        JsonObject nestedPushed = resolver.pushed.get(0);
        assertTrue(nestedPushed.isArray());
        assertArrayEquals(new Object[]{30, 31}, nestedPushed.getItems());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for traverseCollection                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTraverseCollection_ListOfPrimitivesAndJsonObjects() {
        // Prepare a JsonObject that mimics a JSON array of three items:
        // a) plain String,
        // b) a JsonObject representing a map with a @type that resolves to Integer,
        // c) a JsonObject that is a reference to another JsonObject.
        SimpleConverter converter = new SimpleConverter();
        SimpleReferenceTracker tracker = new SimpleReferenceTracker();

        // Reference target (id = 100)
        JsonObject refTarget = new JsonObject();
        refTarget.setValue(999);
        tracker.put(100L, refTarget);

        JsonObject refHolder = new JsonObject();
        // Simulate @ref by setting the internal reference id via reflection (the field is private in the real class)
        // The test accesses the private field "referenceId" directly.
        try {
            java.lang.reflect.Field refIdField = JsonObject.class.getDeclaredField("referenceId");
            refIdField.setAccessible(true);
            refIdField.set(refHolder, 100L);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        JsonObject typedObject = new JsonObject();
        try {
            java.lang.reflect.Field typeField = JsonObject.class.getDeclaredField("type");
            typeField.setAccessible(true);
            typeField.set(typedObject, Integer.class); // @type = Integer
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        typedObject.put("value", "123"); // value that can be converted to Integer

        JsonObject root = new JsonObject();
        root.setItems(new Object[]{
                "plain",
                typedObject,
                refHolder
        });

        // No target collection supplied – resolver must create one (ArrayList)
        TestMapResolver resolver = new TestMapResolver(new SimpleReadOptions(null), tracker, converter);
        resolver.traverseCollection(root);

        // After traversal the JsonObject should be marked finished
        assertTrue(root.isFinished);

        // The resulting collection is stored inside the JsonObject's target
        @SuppressWarnings("unchecked")
        Collection<Object> col = (Collection<Object>) root.getTarget();
        assertEquals(3, col.size());

        Iterator<Object> it = col.iterator();
        assertEquals("plain", it.next()); // first element unchanged

        // Second element should have been converted to Integer (123)
        assertEquals(Integer.valueOf(123), it.next());

        // Third element should be the reference target (999)
        assertEquals(refTarget, it.next());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for resolveArray                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testResolveArray_WithNullSuggestedTypeReturnsObjectArray() {
        TestMapResolver resolver = new TestMapResolver(new SimpleReadOptions(null), new SimpleReferenceTracker(), new SimpleConverter());

        List<Object> list = Arrays.asList("a", "b", "c");
        Object result = resolver.resolveArray(null, list);

        assertTrue(result instanceof Object[]);
        assertArrayEquals(new Object[]{"a", "b", "c"}, (Object[]) result);
    }

    @Test
    public void testResolveArray_WithCollectionSuggestedTypeCreatesCollection() {
        TestMapResolver resolver = new TestMapResolver(new SimpleReadOptions(null), new SimpleReferenceTracker(), new SimpleConverter());

        List<Object> list = Arrays.asList(1, 2, 3);
        // Suggest a concrete collection type – ArrayList
        Type suggested = ArrayList.class;
        Object result = resolver.resolveArray(suggested, list);

        // The resolver should have created a JsonObject whose target is a Collection instance
        assertTrue(result instanceof JsonObject);
        JsonObject json = (JsonObject) result;
        assertTrue(json.getTarget() instanceof Collection);
        @SuppressWarnings("unchecked")
        Collection<Integer> col = (Collection<Integer>) json.getTarget();
        assertEquals(Arrays.asList(1, 2, 3), new ArrayList<>(col));
    }

    @Test
    public void testResolveArray_WithArraySuggestedTypeCreatesArray() {
        TestMapResolver resolver = new TestMapResolver(new SimpleReadOptions(null), new SimpleReferenceTracker(), new SimpleConverter());

        List<Object> list = Arrays.asList("x", "y");
        Type suggested = String[].class;
        Object result = resolver.resolveArray(suggested, list);

        // The resolver should have created a JsonObject whose target is a String[]
        assertTrue(result instanceof JsonObject);
        JsonObject json = (JsonObject) result;
        assertTrue(json.getTarget() instanceof String[]);
        String[] arr = (String[]) json.getTarget();
        assertArrayEquals(new String[]{"x", "y"}, arr);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for readWithFactoryIfExists (trivial)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testReadWithFactoryIfExistsAlwaysReturnsNull() {
        TestMapResolver resolver = new TestMapResolver(new SimpleReadOptions(null), new SimpleReferenceTracker(), new SimpleConverter());
        assertNull(resolver.readWithFactoryIfExists(new Object(), null));
    }
}
