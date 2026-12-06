package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;

public class ArrayFactoryTest {

    /** ----------------------------------------------------------------------
     *  Helper classes & methods
     *  ---------------------------------------------------------------------- */
    /**
     * Minimal concrete Resolver implementation – the abstract methods are
     * no‑ops because the tests only need {@link #getConverter()}.
     */
    private static class TestResolver extends Resolver {
        public TestResolver() {
            super(new ReadOptions(),
                  new ReferenceTracker(),
                  new Converter());
        }

        @Override public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return o;
        }

        @Override protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            /* no‑op */
        }
    }

    /** ----------------------------------------------------------------------
     *  1.  Constructor & getType()
     *  ---------------------------------------------------------------------- */
    @Test
    public void testConstructorAndGetType() {
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        assertEquals("Factory must return the exact type supplied to the constructor",
                     String[].class, factory.getType());
    }

    /** ----------------------------------------------------------------------
     *  2.  isObjectFinal()
     *  ---------------------------------------------------------------------- */
    @Test
    public void testIsObjectFinal() {
        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        assertTrue("ArrayFactory.isObjectFinal() must always return true", factory.isObjectFinal());
    }

    /** ----------------------------------------------------------------------
     *  3.  newInstance() – null JsonArray
     *  ---------------------------------------------------------------------- */
    @Test
    public void testNewInstanceWithNullJsonArray() {
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        JsonObject json = new JsonObject();
        json.setJsonArray(null);               // simulate missing array in JSON
        TestResolver resolver = new TestResolver();

        String[] result = factory.newInstance(String[].class, json, resolver);
        assertNull("When JsonObject.getJsonArray() returns null the target must be null",
                   result);
        assertNull("JsonObject target must be set to null as well",
                   json.getTarget());
    }

    /** ----------------------------------------------------------------------
     *  4.  newInstance() – empty array
     *  ---------------------------------------------------------------------- */
    @Test
    public void testNewInstanceWithEmptyArray() {
        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        JsonObject json = new JsonObject();
        json.setJsonArray(new Object[0]);      // empty JSON array
        TestResolver resolver = new TestResolver();

        Integer[] result = factory.newInstance(Integer[].class, json, resolver);
        assertNotNull("Result must not be null for an empty JSON array", result);
        assertEquals("Length of the created array must be 0", 0, result.length);
        assertSame("JsonObject target must reference the created array",
                   result, json.getTarget());
    }

    /** ----------------------------------------------------------------------
     *  5.  newInstance() – simple primitive wrapper values
     *  ---------------------------------------------------------------------- */
    @Test
    public void testNewInstanceWithSimpleValues() {
        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        JsonObject json = new JsonObject();
        json.setJsonArray(new Object[]{1, 2, 3});
        TestResolver resolver = new TestResolver();

        Integer[] result = factory.newInstance(Integer[].class, json, resolver);
        assertArrayEquals("Array content must match the JSON values", new Integer[]{1, 2, 3}, result);
    }

    /** ----------------------------------------------------------------------
     *  6.  newInstance() – primitive component type (int[])
     *  ---------------------------------------------------------------------- */
    @Test
    public void testNewInstanceWithPrimitiveComponent() {
        ArrayFactory<int[]> factory = new ArrayFactory<>(int[].class);
        JsonObject json = new JsonObject();
        json.setJsonArray(new Object[]{10, 20, 30});
        TestResolver resolver = new TestResolver();

        int[] result = factory.newInstance(int[].class, json, resolver);
        assertArrayEquals("Primitive int[] must be correctly populated", new int[]{10, 20, 30}, result);
    }

    /** ----------------------------------------------------------------------
     *  7.  newInstance() – conversion fallback (String → Integer)
     *  ---------------------------------------------------------------------- */
    @Test
    public void testNewInstanceConversionFallback() {
        // Component type is Integer, but we feed a String that needs conversion.
        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        JsonObject json = new JsonObject();
        json.setJsonArray(new Object[]{"5", null, "7"});
        TestResolver resolver = new TestResolver();

        Integer[] result = factory.newInstance(Integer[].class, json, resolver);
        // Expected: conversion from String to Integer for positions 0 and 2; null stays null.
        assertArrayEquals("Converter fallback must turn String numbers into Integers",
                          new Integer[]{5, null, 7}, result);
    }

    /** ----------------------------------------------------------------------
     *  8.  newInstance() – mixed JsonObject elements (type hint + value)
     *  ---------------------------------------------------------------------- */
    @Test
    public void testNewInstanceWithJsonObjectElements() {
        // Build a JsonObject that mimics {"@type":"java.lang.Long","value":42}
        JsonObject inner = new JsonObject();
        inner.put("@type", Long.class.getName());
        inner.put("value", 42L);
        // The outer JsonObject that represents the array element
        JsonObject wrapper = new JsonObject();
        wrapper.put("@type", JsonObject.class.getName()); // indicate it is a JsonObject
        wrapper.put("value", inner);

        JsonObject json = new JsonObject();
        json.setJsonArray(new Object[]{wrapper, 99}); // second element is a plain Integer

        ArrayFactory<Number[]> factory = new ArrayFactory<>(Number[].class);
        TestResolver resolver = new TestResolver();

        Number[] result = factory.newInstance(Number[].class, json, resolver);
        // The first element should be converted to Long (42L), the second stays as Integer (99)
        assertEquals("First element must be a Long", Long.class, result[0].getClass());
        assertEquals(Long.valueOf(42L), result[0]);
        assertEquals(Integer.valueOf(99), result[1]);
    }

    /** ----------------------------------------------------------------------
     *  9.  newInstance() – null values inside the JSON array
     *  ---------------------------------------------------------------------- */
    @Test
    public void testNewInstanceWithNullElements() {
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        JsonObject json = new JsonObject();
        json.setJsonArray(new Object[]{"alpha", null, "gamma"});
        TestResolver resolver = new TestResolver();

        String[] result = factory.newInstance(String[].class, json, resolver);
        assertArrayEquals("Null entries must be preserved in the resulting array",
                          new String[]{"alpha", null, "gamma"}, result);
    }
}
