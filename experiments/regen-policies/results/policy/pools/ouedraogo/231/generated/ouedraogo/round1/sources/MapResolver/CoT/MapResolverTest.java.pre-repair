package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.lang.reflect.Type;
import java.util.*;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link MapResolver}.
 *
 * The tests are written against the public API of {@code MapResolver} and
 * use very small concrete stub implementations for the abstract collaborators
 * ( {@link ReadOptions}, {@link ReferenceTracker} and {@link Converter} ).
 *
 * The stub implementations provide just enough behaviour for the exercised code
 * paths; they are deliberately simple and do not attempt to emulate the full
 * json‑io library.
 */
public class MapResolverTest
{
    /* -------------------------------------------------------------
     *  1.  Public API of MapResolver
     * ------------------------------------------------------------- */
    // The only public method declared in MapResolver is:
    //   public void traverseFields(final JsonObject jsonObj)
    //
    // The rest of the methods (traverseArray, resolveArray, etc.)
    // are protected and are exercised indirectly via the tests that
    // subclass MapResolver.

    /* -------------------------------------------------------------
     *  2.  Stub collaborators
     * ------------------------------------------------------------- */
    /** Minimal {@link ReadOptions} stub – returns empty injector maps and
     *  treats every class as referenceable. */
    private static class StubReadOptions implements ReadOptions
    {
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
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return true; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return Collections.emptyMap(); }
        @Override public void clearCaches() {}
        @Override public Map<String, java.lang.reflect.Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** Simple {@link ReferenceTracker} that stores a map of id → JsonObject. */
    private static class StubReferenceTracker implements ReferenceTracker
    {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id)
        {
            JsonObject o = map.get(id);
            if (o == null) throw new IllegalArgumentException("No reference for id " + id);
            return o;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Very small {@link Converter} implementation that can convert
     *  Long → Integer and String → Integer (for test purposes). */
    private static class StubConverter implements Converter
    {
        @Override public boolean isConversionSupportedFor(Class<?> source, Class<?> target)
        {
            if (source == Long.class && target == Integer.class) return true;
            if (source == String.class && target == Integer.class) return true;
            return source.isAssignableFrom(target) || target.isAssignableFrom(source);
        }

        @Override public Object convert(Object source, Class<?> target)
        {
            if (source instanceof Long && target == Integer.class)
                return ((Long) source).intValue();
            if (source instanceof String && target == Integer.class)
                return Integer.valueOf((String) source);
            // fallback – return the source unchanged
            return source;
        }

        // The remaining methods of the Converter interface are not needed for the tests
        @Override public boolean isConversionSupportedFor(Type source, Type target) { return false; }
        @Override public Object convert(Object source, Type target) { return source; }
        @Override public Object convert(Object source, Class<?> target, Type genericTarget) { return source; }
        @Override public Object convert(Object source, Class<?> target, Type genericTarget, boolean deep) { return source; }
    }

    /* -------------------------------------------------------------
     *  3.  Testable subclass exposing the protected constructor and
     *      providing simple implementations for the abstract hooks
     *      defined in {@link Resolver}.
     * ------------------------------------------------------------- */
    private static class TestMapResolver extends MapResolver
    {
        TestMapResolver(ReadOptions ro, ReferenceTracker rt, Converter cv)
        {
            super(ro, rt, cv);
        }

        /** No‑op – we do not need a stack for these unit tests. */
        @Override public void push(JsonObject jsonObject) { /* intentionally empty */ }

        /** Simple array element setter using java.lang.reflect.Array. */
        @Override protected void setArrayElement(Object array, int index, Object element)
        {
            java.lang.reflect.Array.set(array, index, element);
        }

        /** Very small createInstance implementation.
         *  It can create:
         *   – an ArrayList for collection types,
         *   – a new array for array types,
         *   – otherwise returns the target already stored in the JsonObject.
         */
        @Override protected Object createInstance(JsonObject jsonObject)
        {
            // If the JsonObject already has a target, return it.
            Object existing = jsonObject.getTarget();
            if (existing != null) return existing;

            // If a concrete type hint is present, honour it.
            Object typeHint = jsonObject.getType();          // public in the real library
            if (typeHint instanceof Class<?>)
            {
                Class<?> clazz = (Class<?>) typeHint;
                if (clazz.isArray())
                {
                    int len = (jsonObject.getItems() != null) ? jsonObject.getItems().length : 0;
                    Object arr = java.lang.reflect.Array.newInstance(clazz.getComponentType(), len);
                    jsonObject.setTarget(arr);
                    return arr;
                }
                if (Collection.class.isAssignableFrom(clazz))
                {
                    try
                    {
                        Collection<?> col = (Collection<?>) clazz.getDeclaredConstructor().newInstance();
                        jsonObject.setTarget(col);
                        return col;
                    }
                    catch (Exception e)
                    {
                        throw new RuntimeException(e);
                    }
                }
            }
            // Default – a simple ArrayList
            List<Object> list = new ArrayList<>();
            jsonObject.setTarget(list);
            return list;
        }
    }

    /* -------------------------------------------------------------
     *  4.  Basic test for traverseFields – simple key/value map
     * ------------------------------------------------------------- */
    @Test
    public void testTraverseFields_SimpleKeyValue()
    {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestMapResolver resolver = new TestMapResolver(ro, rt, cv);

        JsonObject jsonObj = new JsonObject();
        jsonObj.put("name", "John");
        jsonObj.put("age", 30L);               // long value – will stay unchanged because no injector

        resolver.traverseFields(jsonObj);

        assertEquals("John", jsonObj.get("name"));
        assertEquals(30L, jsonObj.get("age"));
    }

    /* -------------------------------------------------------------
     *  5.  Edge case – null value handling
     * ------------------------------------------------------------- */
    @Test
    public void testTraverseFields_NullValue()
    {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestMapResolver resolver = new TestMapResolver(ro, rt, cv);

        JsonObject jsonObj = new JsonObject();
        jsonObj.put("empty", null);

        resolver.traverseFields(jsonObj);

        assertTrue(jsonObj.containsKey("empty"));
        assertNull(jsonObj.get("empty"));
    }

    /* -------------------------------------------------------------
     *  6.  Edge case – array value handling
     * ------------------------------------------------------------- */
    @Test
    public void testTraverseFields_ArrayValue()
    {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestMapResolver resolver = new TestMapResolver(ro, rt, cv);

        String[] strArray = new String[]{"a", "b"};
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("letters", strArray);

        resolver.traverseFields(jsonObj);

        // The original array instance should be stored unchanged.
        assertSame(strArray, jsonObj.get("letters"));
    }

    /* -------------------------------------------------------------
     *  7.  Edge case – @ref handling (reference substitution)
     * ------------------------------------------------------------- */
    @Test
    public void testTraverseFields_ReferenceSubstitution()
    {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestMapResolver resolver = new TestMapResolver(ro, rt, cv);

        // Create the target object that the reference will point to.
        JsonObject target = new JsonObject();
        target.put("value", "referenced");
        // Simulate that the target has an @id of 42
        target.put("@id", 42L);
        rt.put(42L, target);

        // Create a JsonObject that contains an @ref to 42
        JsonObject refHolder = new JsonObject();
        refHolder.put("@ref", 42L);

        JsonObject root = new JsonObject();
        root.put("field", refHolder);

        resolver.traverseFields(root);

        // After traversal the field should now reference the actual target object.
        Object after = root.get("field");
        assertTrue(after instanceof JsonObject);
        JsonObject afterObj = (JsonObject) after;
        assertEquals("referenced", afterObj.get("value"));
    }

    /* -------------------------------------------------------------
     *  8.  Basic test for resolveArray – null suggested type
     * ------------------------------------------------------------- */
    @Test
    public void testResolveArray_NullSuggestedType()
    {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestMapResolver resolver = new TestMapResolver(ro, rt, cv);

        List<Object> list = Arrays.asList(1, 2, 3);
        Object result = resolver.resolveArray(null, list);

        // With null suggested type the method should return a plain Object[]
        assertTrue(result instanceof Object[]);
        assertArrayEquals(new Object[]{1, 2, 3}, (Object[]) result);
    }

    /* -------------------------------------------------------------
     *  9.  resolveArray with a concrete collection type (ArrayList)
     * ------------------------------------------------------------- */
    @Test
    public void testResolveArray_CollectionType()
    {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestMapResolver resolver = new TestMapResolver(ro, rt, cv);

        List<Object> list = Arrays.asList("a", "b");
        Type suggested = java.util.ArrayList.class;   // raw type, no generics needed for the test

        Object result = resolver.resolveArray(suggested, list);

        // The returned object should be a JsonObject whose target is an ArrayList with the same elements.
        assertTrue(result instanceof JsonObject);
        JsonObject jsonResult = (JsonObject) result;
        Object target = jsonResult.getTarget();
        assertTrue(target instanceof List);
        @SuppressWarnings("unchecked")
        List<Object> targetList = (List<Object>) target;
        assertEquals(Arrays.asList("a", "b"), targetList);
    }

    /* -------------------------------------------------------------
     * 10.  resolveArray with an array type (String[])
     * ------------------------------------------------------------- */
    @Test
    public void testResolveArray_ArrayType()
    {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestMapResolver resolver = new TestMapResolver(ro, rt, cv);

        List<Object> list = Arrays.asList("x", "y");
        Type suggested = String[].class;

        Object result = resolver.resolveArray(suggested, list);

        assertTrue(result instanceof JsonObject);
        JsonObject jsonResult = (JsonObject) result;
        Object target = jsonResult.getTarget();
        assertTrue(target.getClass().isArray());
        assertArrayEquals(new String[]{"x", "y"}, (Object[]) target);
    }

    /* -------------------------------------------------------------
     * 11.  traverseArray – empty items (early return)
     * ------------------------------------------------------------- */
    @Test
    public void testTraverseArray_EmptyItems()
    {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestMapResolver resolver = new TestMapResolver(ro, rt, cv);

        JsonObject jsonArray = new JsonObject();
        jsonArray.setItems(new Object[0]);   // empty array
        // No target – the method should simply return without error.
        resolver.traverseArray(jsonArray);
        // The jsonArray should be marked finished.
        assertTrue(jsonArray.isFinished);
    }

    /* -------------------------------------------------------------
     * 12.  traverseArray – conversion of primitive wrapper to target type
     * ------------------------------------------------------------- */
    @Test
    public void testTraverseArray_Conversion()
    {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestMapResolver resolver = new TestMapResolver(ro, rt, cv);

        // Target array of Integer values
        Integer[] targetArray = new Integer[2];
        JsonObject jsonArray = new JsonObject();
        jsonArray.setTarget(targetArray);
        jsonArray.setItems(new Object[]{10L, 20L}); // Long values that can be converted to Integer

        resolver.traverseArray(jsonArray);

        assertArrayEquals(new Integer[]{10, 20}, targetArray);
    }

    /* -------------------------------------------------------------
     * 13.  traverseArray – nested JsonObject array handling
     * ------------------------------------------------------------- */
    @Test
    public void testTraverseArray_NestedArray()
    {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestMapResolver resolver = new TestMapResolver(ro, rt, cv);

        // Outer array will contain a single nested array.
        JsonObject inner = new JsonObject();
        inner.setItems(new Object[]{"inner1", "inner2"});
        inner.setType(Object[].class);   // hint that inner is an array

        JsonObject outer = new JsonObject();
        outer.setItems(new Object[]{inner});
        Object[] outerTarget = new Object[1];
        outer.setTarget(outerTarget);

        resolver.traverseArray(outer);

        // After processing, the inner JsonObject should have been turned into a real array
        assertTrue(outerTarget[0] instanceof Object[]);
        assertArrayEquals(new Object[]{"inner1", "inner2"}, (Object[]) outerTarget[0]);
    }
}
