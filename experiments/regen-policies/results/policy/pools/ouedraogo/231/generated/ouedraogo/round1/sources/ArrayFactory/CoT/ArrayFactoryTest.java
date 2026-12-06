package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class ArrayFactoryTest {

    /**
     * Helper concrete Resolver implementation used only for testing.
     * It supplies a very simple Converter that performs a few basic
     * conversions (String → Integer, String → Long, etc.) and otherwise
     * returns the supplied value unchanged.
     */
    private static class TestResolver extends Resolver {
        private final Converter converter = new Converter() {
            @Override
            public Object convert(Object value, Class<?> targetClass) {
                if (value == null) return null;
                // identity conversion
                if (targetClass.isInstance(value)) return value;

                // simple String → primitive wrapper conversions
                if (value instanceof String) {
                    String s = (String) value;
                    if (targetClass == Integer.class || targetClass == int.class) {
                        return Integer.valueOf(s);
                    }
                    if (targetClass == Long.class || targetClass == long.class) {
                        return Long.valueOf(s);
                    }
                    if (targetClass == Double.class || targetClass == double.class) {
                        return Double.valueOf(s);
                    }
                    if (targetClass == Float.class || targetClass == float.class) {
                        return Float.valueOf(s);
                    }
                    if (targetClass == Short.class || targetClass == short.class) {
                        return Short.valueOf(s);
                    }
                    if (targetClass == Byte.class || targetClass == byte.class) {
                        return Byte.valueOf(s);
                    }
                    if (targetClass == Boolean.class || targetClass == boolean.class) {
                        return Boolean.valueOf(s);
                    }
                }
                // fallback – just return the original value (may cause a later failure)
                return value;
            }

            // The real Converter interface has many overloads; we only need this one for the tests.
        };

        public TestResolver() {
            super(new ReadOptions(), new ReferenceTracker(), null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // No‑op for tests
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Type compType) {
            return o;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // No‑op for tests
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // No‑op for tests
        }

        @Override
        protected Object resolveArray(Type suggestedType, java.util.List<Object> list) {
            return null;
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
            // No‑op for tests
        }

        @Override
        public Converter getConverter() {
            return converter;
        }
    }

    // ----------------------------------------------------------------------
    //  1.  List of public methods (extracted from ArrayFactory)
    // ----------------------------------------------------------------------
    // public ArrayFactory(Class<T> c)
    // public T newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
    // public Class<?> getType()
    // public boolean isObjectFinal()
    // ----------------------------------------------------------------------


    // ----------------------------------------------------------------------
    //  2.  Basic test cases for each public method
    // ----------------------------------------------------------------------


    @Test
    public void testConstructorAndGetType() {
        ArrayFactory<int[]> factory = new ArrayFactory<>(int[].class);
        assertEquals(int[].class, factory.getType());
    }

    @Test
    public void testIsObjectFinal() {
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        assertTrue(factory.isObjectFinal());
    }

    @Test
    public void testNewInstance_WithNullItems_ShouldReturnNullTarget() {
        JsonObject json = new JsonObject();
        json.setItems(null);                       // items == null
        ArrayFactory<Object[]> factory = new ArrayFactory<>(Object[].class);
        TestResolver resolver = new TestResolver();

        Object result = factory.newInstance(Object[].class, json, resolver);
        // The factory stores the created array (null) as the target of the JsonObject
        // and then returns that target. Hence we expect a null return value.
        assertNull(result);
    }

    @Test
    public void testNewInstance_WithPrimitiveIntArray() {
        JsonObject json = new JsonObject();
        json.setItems(new Object[]{1, 2, 3});      // Integer objects, will be converted to int
        ArrayFactory<int[]> factory = new ArrayFactory<>(int[].class);
        TestResolver resolver = new TestResolver();

        Object result = factory.newInstance(int[].class, json, resolver);
        assertTrue(result instanceof int[]);
        int[] arr = (int[]) result;
        assertArrayEquals(new int[]{1, 2, 3}, arr);
    }

    @Test
    public void testNewInstance_WithObjectArrayAndNullElements() {
        JsonObject json = new JsonObject();
        json.setItems(new Object[]{null, "hello", null});
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        TestResolver resolver = new TestResolver();

        Object result = factory.newInstance(String[].class, json, resolver);
        assertTrue(result instanceof String[]);
        String[] arr = (String[]) result;
        assertArrayEquals(new String[]{null, "hello", null}, arr);
    }

    // ----------------------------------------------------------------------
    //  3.  Edge‑case / exception handling tests
    // ----------------------------------------------------------------------


    @Test
    public void testNewInstance_ConversionFallbackWhenArraySetFails() {
        // Component type is Integer, but we provide a String that cannot be directly stored.
        JsonObject json = new JsonObject();
        json.setItems(new Object[]{"123", "456"});   // Strings need conversion to Integer
        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        TestResolver resolver = new TestResolver();

        Object result = factory.newInstance(Integer[].class, json, resolver);
        assertTrue(result instanceof Integer[]);
        Integer[] arr = (Integer[]) result;
        assertArrayEquals(new Integer[]{123, 456}, arr);
    }

    @Test
    public void testNewInstance_EmptyArray() {
        JsonObject json = new JsonObject();
        json.setItems(new Object[0]);               // empty array
        ArrayFactory<double[]> factory = new ArrayFactory<>(double[].class);
        TestResolver resolver = new TestResolver();

        Object result = factory.newInstance(double[].class, json, resolver);
        assertTrue(result instanceof double[]);
        double[] arr = (double[]) result;
        assertEquals(0, arr.length);
    }

    @Test
    public void testNewInstance_WithMixedNullAndConvertibleValues() {
        JsonObject json = new JsonObject();
        json.setItems(new Object[]{null, "42", null, "3.14"});
        ArrayFactory<Number[]> factory = new ArrayFactory<>(Number[].class);
        TestResolver resolver = new TestResolver();

        Object result = factory.newInstance(Number[].class, json, resolver);
        assertTrue(result instanceof Number[]);
        Number[] arr = (Number[]) result;
        assertEquals(4, arr.length);
        assertNull(arr[0]);
        assertEquals(42, arr[1]);          // converted from "42" → Integer
        assertNull(arr[2]);
        assertEquals(3.14, arr[3]);        // converted from "3.14" → Double
    }

    // ----------------------------------------------------------------------
    //  4.  Summary
    // ----------------------------------------------------------------------
    // The above test suite covers:
    //   • Basic contract of getType() and isObjectFinal()
    //   • Normal path for primitive and object arrays
    //   • Null items handling
    //   • Empty array handling
    //   • Conversion fallback when Array.set throws (e.g., String → Integer)
    //   • Mixed null / convertible values
    // ----------------------------------------------------------------------
}
