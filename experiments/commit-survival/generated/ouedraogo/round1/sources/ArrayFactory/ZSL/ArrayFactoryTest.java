package com.cedarsoftware.io.factory;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Array;

import static org.junit.Assert.*;

public class ArrayFactoryTest {

    /**
     * Minimal concrete Resolver that only supplies a Converter.
     * All abstract methods are implemented as no‑ops or dummy returns because the
     * ArrayFactory only uses {@code getConverter()}.
     */
    private static class TestResolver extends Resolver {
        public TestResolver(Converter converter) {
            super(new ReadOptions(), new ReferenceTracker(), converter);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }

        @Override
        protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) { /* no‑op */ }

        @Override
        protected void traverseMap(JsonObject jsonObj) { /* no‑op */ }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) { return false; }

        @Override
        public boolean isConvertable(Class<?> type) { return true; }
    }

    /**
     * Very small Converter implementation used only for the tests.
     * It converts:
     *   – to String: source.toString()
     *   – otherwise: returns the source unchanged.
     */
    private static class SimpleConverter extends Converter {
        @Override
        public Object convert(Object source, Class<?> target) {
            if (source == null) {
                return null;
            }
            if (target == String.class) {
                return source.toString();
            }
            // For all other target types just return the source (the test data is already of the correct type)
            return source;
        }
    }

    @Test
    public void testGetTypeAndIsObjectFinal() {
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        assertEquals(String[].class, factory.getType());
        assertTrue(factory.isObjectFinal());
    }

    @Test
    public void testNewInstanceWithNullJsonArray() {
        JsonObject json = new JsonObject();
        json.setJsonArray(null); // simulate missing array

        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        TestResolver resolver = new TestResolver(new SimpleConverter());

        Integer[] result = factory.newInstance(null, json, resolver);
        assertNull("Result should be null when JsonObject contains a null jsonArray", result);
        assertNull("JsonObject target must be set to null", json.getValue()); // JsonObject stores the target via setTarget internally
    }

    @Test
    public void testNewInstanceWithSimpleValues() {
        // Prepare a JsonObject that holds an array of Integer values
        JsonObject json = new JsonObject();
        Object[] source = new Object[] { 1, 2, 3 };
        json.setJsonArray(source);

        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        TestResolver resolver = new TestResolver(new SimpleConverter());

        Integer[] result = factory.newInstance(null, json, resolver);
        assertNotNull("Resulting array must not be null", result);
        assertEquals("Array length must match source", source.length, result.length);
        assertArrayEquals("Array contents must be equal to source values", new Integer[]{1,2,3}, result);
    }

    @Test
    public void testNewInstanceWhenArraySetThrowsException_andConverterHandlesIt() {
        // The component type is String, but we supply an Integer value.
        // Array.set will throw IllegalArgumentException, causing the catch block
        // to invoke the converter, which turns the Integer into its String representation.
        JsonObject json = new JsonObject();
        Object[] source = new Object[] { 42 };
        json.setJsonArray(source);

        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        TestResolver resolver = new TestResolver(new SimpleConverter());

        String[] result = factory.newInstance(null, json, resolver);
        assertNotNull("Resulting array must not be null", result);
        assertEquals(1, result.length);
        assertEquals("42", result[0]); // Converter should have transformed the Integer to a String
    }

    @Test
    public void testNewInstanceWithMixedNullAndNonNullElements() {
        // Verify that null elements are preserved and non‑null elements are converted correctly.
        JsonObject json = new JsonObject();
        Object[] source = new Object[] { null, 7, null, 9 };
        json.setJsonArray(source);

        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        TestResolver resolver = new TestResolver(new SimpleConverter());

        Integer[] result = factory.newInstance(null, json, resolver);
        assertNotNull(result);
        assertEquals(4, result.length);
        assertNull(result[0]);
        assertEquals(Integer.valueOf(7), result[1]);
        assertNull(result[2]);
        assertEquals(Integer.valueOf(9), result[3]);
    }
}
