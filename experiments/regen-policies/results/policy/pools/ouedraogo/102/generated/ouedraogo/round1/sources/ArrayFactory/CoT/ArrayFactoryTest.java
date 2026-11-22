package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Array;
import java.util.List;

import static org.junit.Assert.*;

public class ArrayFactoryTest {

    /** -----------------------------------------------------------------
     *  Minimal concrete Resolver required for the tests.
     *  ----------------------------------------------------------------- */
    private static class TestResolver extends Resolver {
        private final Converter converter = new Converter();

        TestResolver() {
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
        }

        @Override public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return o;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) {
            return null;
        }
    }

    private final TestResolver resolver = new TestResolver();

    /* --------------------------------------------------------------- *
     *  1. getType()
     * --------------------------------------------------------------- */
    @Test
    public void testGetTypeReturnsConstructorClass() {
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        assertEquals(String[].class, factory.getType());
    }

    /* --------------------------------------------------------------- *
     *  2. isObjectFinal()
     * --------------------------------------------------------------- */
    @Test
    public void testIsObjectFinalIsAlwaysTrue() {
        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        assertTrue(factory.isObjectFinal());
    }

    /* --------------------------------------------------------------- *
     *  3. newInstance – items == null
     * --------------------------------------------------------------- */
    @Test
    public void testNewInstanceWithNullItemsReturnsNull() {
        JsonObject json = new JsonObject();            // no items set → getItems() == null
        ArrayFactory<Object> factory = new ArrayFactory<>(Object.class);
        Object result = factory.newInstance(Object.class, json, resolver);
        assertNull(result);
    }

    /* --------------------------------------------------------------- *
     *  4. newInstance – primitive int[] array
     * --------------------------------------------------------------- */
    @Test
    public void testNewInstanceCreatesPrimitiveIntArray() {
        JsonObject json = new JsonObject();
        json.setItems(new Object[]{1, 2, 3});          // items are Numbers
        ArrayFactory<int[]> factory = new ArrayFactory<>(int[].class);

        int[] result = (int[]) factory.newInstance(int[].class, json, resolver);
        assertNotNull(result);
        assertEquals(3, result.length);
        assertArrayEquals(new int[]{1, 2, 3}, result);
    }

    /* --------------------------------------------------------------- *
     *  5. newInstance – object array (String[])
     * --------------------------------------------------------------- */
    @Test
    public void testNewInstanceCreatesObjectArray() {
        JsonObject json = new JsonObject();
        json.setItems(new Object[]{"a", "b", "c"});
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);

        String[] result = (String[]) factory.newInstance(String[].class, json, resolver);
        assertNotNull(result);
        assertEquals(3, result.length);
        assertArrayEquals(new String[]{"a", "b", "c"}, result);
    }

    /* --------------------------------------------------------------- *
     *  6. newInstance – JsonObject elements (unwrap & convert)
     * --------------------------------------------------------------- */
    @Test
    public void testNewInstanceUnwrapsJsonObjectValues() {
        JsonObject val1 = new JsonObject();
        val1.setValue(10);                 // Integer value
        JsonObject val2 = new JsonObject();
        val2.setValue(20);

        JsonObject wrapper = new JsonObject();
        wrapper.setItems(new Object[]{val1, val2});

        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        Integer[] result = (Integer[]) factory.newInstance(Integer[].class, wrapper, resolver);

        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals(Integer.valueOf(10), result[0]);
        assertEquals(Integer.valueOf(20), result[1]);
    }

    /* --------------------------------------------------------------- *
     *  7. newInstance – null element inside items
     * --------------------------------------------------------------- */
    @Test
    public void testNewInstanceLeavesDefaultForNullElements() {
        JsonObject json = new JsonObject();
        json.setItems(new Object[]{null, 5});
        ArrayFactory<int[]> factory = new ArrayFactory<>(int[].class);

        int[] result = (int[]) factory.newInstance(int[].class, json, resolver);
        assertNotNull(result);
        assertEquals(2, result.length);
        // first element stays default 0, second is 5
        assertEquals(0, result[0]);
        assertEquals(5, result[1]);
    }

    /* --------------------------------------------------------------- *
     *  8. newInstance – conversion exception fallback path
     * --------------------------------------------------------------- */
    @Test
    public void testNewInstanceFallbackConversionWhenArraySetFails() {
        // Force a failure: component type is int, but we give a String that cannot be
        // directly stored via Array.set (illegal argument). The catch‑block will invoke
        // the resolver's Converter, which for this test we let parse the String.
        JsonObject json = new JsonObject();
        json.setItems(new Object[]{"42"});   // String that can be converted to int

        // Use a custom Converter that knows how to turn a String into an Integer.
        Converter smartConverter = new Converter() {
            @Override
            public Object convert(Object value, Class<?> toClass) {
                if (toClass == int.class || toClass == Integer.class) {
                    return Integer.parseInt(value.toString());
                }
                return super.convert(value, toClass);
            }
        };
        // Minimal resolver that returns our smart converter
        Resolver smartResolver = new Resolver(new ReadOptions(), new ReferenceTracker(), smartConverter) {
            @Override public void traverseFields(JsonObject jsonObj) { }
            @Override protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) { return o; }
            @Override protected void traverseCollection(JsonObject jsonObj) { }
            @Override protected void traverseArray(JsonObject jsonObj) { }
            @Override protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) { return null; }
        };

        ArrayFactory<int[]> factory = new ArrayFactory<>(int[].class);
        int[] result = (int[]) factory.newInstance(int[].class, json, smartResolver);
        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals(42, result[0]);   // conversion succeeded via fallback
    }

    /* --------------------------------------------------------------- *
     *  9. newInstance – empty array handling
     * --------------------------------------------------------------- */
    @Test
    public void testNewInstanceWithEmptyItemsCreatesEmptyArray() {
        JsonObject json = new JsonObject();
        json.setItems(new Object[0]);   // empty array
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);

        String[] result = (String[]) factory.newInstance(String[].class, json, resolver);
        assertNotNull(result);
        assertEquals(0, result.length);
    }
}
