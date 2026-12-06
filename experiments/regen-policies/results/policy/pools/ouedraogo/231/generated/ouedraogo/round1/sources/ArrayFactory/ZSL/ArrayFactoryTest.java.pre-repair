package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.List;

import static org.junit.Assert.*;

public class ArrayFactoryTest {

    /**
     * Minimal concrete Resolver implementation needed for the tests.
     * All abstract methods are given no‑op implementations because the
     * ArrayFactory only uses {@link Resolver#getConverter()}.
     */
    private static class TestResolver extends Resolver {
        public TestResolver() {
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Type compType) {
            return o; // simply return the object unchanged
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
        protected Object resolveArray(Type suggestedType, List<Object> list) {
            return null; // not needed for these tests
        }
    }

    private final Resolver resolver = new TestResolver();

    @Test
    public void testNewInstanceWithNullItemsReturnsNull() {
        JsonObject json = new JsonObject();
        json.setItems(null);                     // simulate missing "items" field

        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        Object result = factory.newInstance(String[].class, json, resolver);

        assertNull("Result should be null when JsonObject items are null", result);
    }

    @Test
    public void testNewInstanceWithStringValues() {
        JsonObject json = new JsonObject();
        Object[] items = new Object[]{"alpha", "beta", "gamma"};
        json.setItems(items);

        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        Object result = factory.newInstance(String[].class, json, resolver);

        assertTrue("Result should be a String[]", result instanceof String[]);
        String[] array = (String[]) result;
        assertArrayEquals(new String[]{"alpha", "beta", "gamma"}, array);
    }

    @Test
    public void testNewInstanceWithIntegerObjects() {
        JsonObject json = new JsonObject();
        Object[] items = new Object[]{1, 2, 3};
        json.setItems(items);

        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        Object result = factory.newInstance(Integer[].class, json, resolver);

        assertTrue("Result should be an Integer[]", result instanceof Integer[]);
        Integer[] array = (Integer[]) result;
        assertArrayEquals(new Integer[]{1, 2, 3}, array);
    }

    @Test
    public void testNewInstanceWithPrimitiveIntArray() {
        JsonObject json = new JsonObject();
        Object[] items = new Object[]{4, 5, 6};
        json.setItems(items);

        ArrayFactory<int[]> factory = new ArrayFactory<>(int[].class);
        Object result = factory.newInstance(int[].class, json, resolver);

        assertTrue("Result should be an int[]", result instanceof int[]);
        int[] array = (int[]) result;
        assertArrayEquals(new int[]{4, 5, 6}, array);
    }

    @Test
    public void testIsObjectFinalAlwaysTrue() {
        ArrayFactory<Object> factory = new ArrayFactory<>(Object[].class);
        assertTrue("isObjectFinal must always return true", factory.isObjectFinal());
    }
}
