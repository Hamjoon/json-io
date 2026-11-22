package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.util.Arrays;

import static org.junit.Assert.*;

public class ArrayFactoryTest {

    /**
     * Helper method that creates a Resolver instance without the need to
     * subclass any library abstract class.  The JsonReader constructor
     * creates a concrete Resolver implementation which we can obtain via
     * {@code getResolver()}.
     */
    private Resolver getResolver() {
        // an empty JSON document is sufficient – the resolver does not need
        // any actual data for the tests that follow.
        JsonReader reader = new JsonReader(new ByteArrayInputStream(new byte[0]), new ReadOptions());
        return reader.getResolver();
    }

    @Test
    public void testGetTypeReturnsConstructorClass() {
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        assertEquals(String[].class, factory.getType());
    }

    @Test
    public void testIsObjectFinalAlwaysTrue() {
        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        assertTrue(factory.isObjectFinal());
    }

    @Test
    public void testNewInstanceWithNullJsonArrayReturnsNull() {
        Resolver resolver = getResolver();
        ArrayFactory<Object[]> factory = new ArrayFactory<>(Object[].class);

        JsonObject jObj = new JsonObject();
        jObj.setJsonArray(null);   // simulate missing array in JSON

        Object result = factory.newInstance(Object[].class, jObj, resolver);
        assertNull("Factory should return null when JsonObject has no array", result);
    }

    @Test
    public void testNewInstanceCreatesArrayWithPrimitiveWrapperValues() {
        Resolver resolver = getResolver();
        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);

        // JSON array: [1, 2, null, 4]
        JsonObject jObj = new JsonObject();
        Object[] jsonArray = new Object[]{1, 2, null, 4};
        jObj.setJsonArray(jsonArray);

        Integer[] result = factory.newInstance(Integer[].class, jObj, resolver);
        assertNotNull("Resulting array must not be null", result);
        assertArrayEquals(new Integer[]{1, 2, null, 4}, result);
    }

    @Test
    public void testNewInstanceConvertsStringValuesToTargetComponentType() {
        Resolver resolver = getResolver();
        // Target array type is Double[]
        ArrayFactory<Double[]> factory = new ArrayFactory<>(Double[].class);

        // JSON array contains numeric strings that need conversion: ["3.14", "2.71"]
        JsonObject jObj = new JsonObject();
        Object[] jsonArray = new Object[]{"3.14", "2.71"};
        jObj.setJsonArray(jsonArray);

        Double[] result = factory.newInstance(Double[].class, jObj, resolver);
        assertNotNull(result);
        assertArrayEquals(new Double[]{3.14, 2.71}, result);
    }

    @Test
    public void testNewInstanceHandlesMixedJsonObjectAndRawValues() {
        Resolver resolver = getResolver();
        // Target type is Long[]
        ArrayFactory<Long[]> factory = new ArrayFactory<>(Long[].class);

        // First element is a raw integer, second is a JsonObject that carries type info,
        // third is a raw string that needs conversion.
        JsonObject inner = new JsonObject();
        // The library uses the special key "@type" to store the declared Java type.
        // We simulate that by putting the key the same way the library expects.
        inner.put("@type", "java.lang.Integer");
        inner.put("value", 42); // the actual numeric value

        JsonObject jObj = new JsonObject();
        Object[] jsonArray = new Object[]{5, inner, "100"};
        jObj.setJsonArray(jsonArray);

        Long[] result = factory.newInstance(Long[].class, jObj, resolver);
        assertNotNull(result);
        // Expected conversion: 5 -> 5L, inner (Integer 42) -> 42L, "100" -> 100L
        assertArrayEquals(new Long[]{5L, 42L, 100L}, result);
    }

    @Test
    public void testNewInstanceArrayLengthZero() {
        Resolver resolver = getResolver();
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);

        JsonObject jObj = new JsonObject();
        jObj.setJsonArray(new Object[0]); // empty array

        String[] result = factory.newInstance(String[].class, jObj, resolver);
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testNewInstanceArrayWithAllNullElements() {
        Resolver resolver = getResolver();
        ArrayFactory<Object[]> factory = new ArrayFactory<>(Object[].class);

        JsonObject jObj = new JsonObject();
        jObj.setJsonArray(new Object[]{null, null, null});

        Object[] result = factory.newInstance(Object[].class, jObj, resolver);
        assertNotNull(result);
        assertEquals(3, result.length);
        assertTrue(Arrays.stream(result).allMatch(e -> e == null));
    }
}
