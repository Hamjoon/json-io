package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Array;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class ArrayFactoryTest {

    /** -----------------------------------------------------------------------
     *  Helper classes
     *  ---------------------------------------------------------------------*/

    /**
     * Very small stub implementation of {@link Converter}.  It only knows how to
     * convert between {@link String} and the primitive numeric types used in the
     * tests.  All other values are returned unchanged (or cast when possible).
     */
    private static class StubConverter extends Converter {
        @Override
        public Object convert(Object value, Class<?> targetClass) {
            if (value == null) {
                return null;
            }
            // Direct assignment works
            if (targetClass.isInstance(value) || targetClass.isPrimitive()) {
                // handle primitive wrappers
                if (targetClass.isPrimitive()) {
                    if (targetClass == int.class && value instanceof Number) {
                        return ((Number) value).intValue();
                    }
                    if (targetClass == long.class && value instanceof Number) {
                        return ((Number) value).longValue();
                    }
                    if (targetClass == double.class && value instanceof Number) {
                        return ((Number) value).doubleValue();
                    }
                    if (targetClass == float.class && value instanceof Number) {
                        return ((Number) value).floatValue();
                    }
                    if (targetClass == short.class && value instanceof Number) {
                        return ((Number) value).shortValue();
                    }
                    if (targetClass == byte.class && value instanceof Number) {
                        return ((Number) value).byteValue();
                    }
                    if (targetClass == boolean.class && value instanceof Boolean) {
                        return value;
                    }
                    if (targetClass == char.class && value instanceof Character) {
                        return value;
                    }
                }
                return value;
            }

            // Simple String → Number conversion
            if (targetClass == Integer.class || targetClass == int.class) {
                return Integer.valueOf(value.toString());
            }
            if (targetClass == Long.class || targetClass == long.class) {
                return Long.valueOf(value.toString());
            }
            if (targetClass == Double.class || targetClass == double.class) {
                return Double.valueOf(value.toString());
            }
            if (targetClass == Float.class || targetClass == float.class) {
                return Float.valueOf(value.toString());
            }
            if (targetClass == Short.class || targetClass == short.class) {
                return Short.valueOf(value.toString());
            }
            if (targetClass == Byte.class || targetClass == byte.class) {
                return Byte.valueOf(value.toString());
            }
            // Fallback – return the original value (test will fail if this is insufficient)
            return value;
        }
    }

    /**
     * Minimal concrete {@link Resolver} used only to provide a {@link Converter}
     * instance to the {@link ArrayFactory}.  All abstract methods are implemented
     * as no‑ops because they are never exercised by the code under test.
     */
    private static class TestResolver extends Resolver {

        public TestResolver() {
            super(null, null, new StubConverter());
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return o;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) {
            return null;
        }
    }

    /** -----------------------------------------------------------------------
     *  1.  Public method signatures extracted from ArrayFactory
     *  ---------------------------------------------------------------------*/

    // public ArrayFactory(Class<T> c)
    // public T newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
    // public Class<?> getType()
    // public boolean isObjectFinal()

    /** -----------------------------------------------------------------------
     *  2.  Basic test cases for each public method
     *  ---------------------------------------------------------------------*/

    @Test
    public void testGetTypeReturnsProvidedClass() {
        ArrayFactory<int[]> factory = new ArrayFactory<>(int[].class);
        assertEquals(int[].class, factory.getType());
    }

    @Test
    public void testIsObjectFinalAlwaysTrue() {
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        assertTrue(factory.isObjectFinal());
    }

    /** -----------------------------------------------------------------------
     *  3.  Edge‑case & exception handling tests for newInstance(...)
     *  ---------------------------------------------------------------------*/

    @Test
    public void testNewInstanceWithNullItemsReturnsNullTarget() {
        // JsonObject with no items (null)
        JsonObject json = new JsonObject();
        json.setItems(null);               // items == null
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        TestResolver resolver = new TestResolver();

        String[] result = factory.newInstance(String[].class, json, resolver);
        // The method returns the object set as target – which should be null
        assertNull(result);
    }

    @Test
    public void testNewInstanceCreatesEmptyArrayWhenLengthZero() {
        JsonObject json = new JsonObject();
        json.setItems(new Object[0]);     // empty array

        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        TestResolver resolver = new TestResolver();

        Integer[] result = factory.newInstance(Integer[].class, json, resolver);
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testNewInstanceCopiesPrimitiveIntValues() {
        JsonObject json = new JsonObject();
        json.setItems(new Object[]{1, 2, 3});

        ArrayFactory<int[]> factory = new ArrayFactory<>(int[].class);
        TestResolver resolver = new TestResolver();

        int[] result = factory.newInstance(int[].class, json, resolver);
        assertNotNull(result);
        assertEquals(3, result.length);
        assertArrayEquals(new int[]{1, 2, 3}, result);
    }

    @Test
    public void testNewInstanceHandlesNullElementsInsideArray() {
        JsonObject json = new JsonObject();
        json.setItems(new Object[]{null, "hello", null});

        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        TestResolver resolver = new TestResolver();

        String[] result = factory.newInstance(String[].class, json, resolver);
        assertNotNull(result);
        assertEquals(3, result.length);
        assertNull(result[0]);
        assertEquals("hello", result[1]);
        assertNull(result[2]);
    }

    @Test
    public void testNewInstanceFallsBackToConverterWhenDirectSetFails() {
        // Component type = Integer, but we provide a String that cannot be set directly.
        JsonObject json = new JsonObject();
        json.setItems(new Object[]{"42", "7"});

        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        TestResolver resolver = new TestResolver();

        Integer[] result = factory.newInstance(Integer[].class, json, resolver);
        assertNotNull(result);
        assertEquals(2, result.length);
        // Values must be converted from String to Integer via the fallback converter
        assertEquals(Integer.valueOf(42), result[0]);
        assertEquals(Integer.valueOf(7), result[1]);
    }

    /** -----------------------------------------------------------------------
     *  4.  Combined test suite (already merged above)
     *  ---------------------------------------------------------------------*/

    // All tests are in this file; JUnit will run each @Test method.
}
