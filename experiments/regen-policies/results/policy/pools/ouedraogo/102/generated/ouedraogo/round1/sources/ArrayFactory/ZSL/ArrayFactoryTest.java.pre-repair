package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Array;

import static org.junit.Assert.*;

public class ArrayFactoryTest {

    /**
     * Helper that creates a Resolver instance via JsonReader. The JsonReader constructor that
     * takes a {@link ReadOptions} creates an internal concrete {@link Resolver} implementation,
     * which we can obtain through {@code getResolver()}.
     */
    private Resolver getResolver() {
        JsonReader reader = new JsonReader(new ReadOptions());
        return reader.getResolver();
    }

    /**
     * Verifies that when the {@link JsonObject} contains a {@code null} items array,
     * {@link ArrayFactory#newInstance(Class, JsonObject, Resolver)} returns {@code null}
     * and does not throw an exception.
     */
    @Test
    public void testNewInstance_WithNullItems_ReturnsNull() {
        Resolver resolver = getResolver();
        JsonObject jObj = new JsonObject();
        // Explicitly set items to null (default is null, but we are explicit for readability)
        jObj.setItems(null);

        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        Integer[] result = factory.newInstance(null, jObj, resolver);

        assertNull("Result should be null when JsonObject items are null", result);
    }

    /**
     * Tests conversion of a simple array of boxed integers.
     */
    @Test
    public void testNewInstance_WithSimpleIntegerArray() {
        Resolver resolver = getResolver();

        // Prepare a JsonObject that contains an Object[] of Integer values
        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[]{1, 2, 3});

        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        Integer[] result = factory.newInstance(null, jObj, resolver);

        assertNotNull("Resulting array should not be null", result);
        assertEquals("Array length should match input length", 3, result.length);
        assertArrayEquals("Array contents should be converted correctly",
                new Integer[]{1, 2, 3}, result);
    }

    /**
     * Tests conversion of a primitive {@code int[]} array.
     */
    @Test
    public void testNewInstance_WithPrimitiveIntArray() {
        Resolver resolver = getResolver();

        JsonObject jObj = new JsonObject();
        // The JsonObject stores items as Object[]; each entry is a Number which should be converted
        // to the primitive {@code int} component type.
        jObj.setItems(new Object[]{10, 20, 30});

        ArrayFactory<int[]> factory = new ArrayFactory<>(int[].class);
        int[] result = factory.newInstance(null, jObj, resolver);

        assertNotNull("Resulting primitive array should not be null", result);
        assertEquals("Array length should match input length", 3, result.length);
        assertArrayEquals("Primitive int array should contain expected values",
                new int[]{10, 20, 30}, result);
    }

    /**
     * Tests handling of {@link JsonObject} elements inside the items array.
     * Each element is itself a {@code JsonObject} that holds a raw value.
     * The factory should extract the value and convert it to the target component type.
     */
    @Test
    public void testNewInstance_WithJsonObjectElements() {
        Resolver resolver = getResolver();

        // Create a JsonObject that wraps a raw integer value.
        JsonObject inner = new JsonObject();
        inner.setValue(42); // No explicit type; the factory will fall back to component type.

        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[]{inner});

        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        Integer[] result = factory.newInstance(null, jObj, resolver);

        assertNotNull("Result should not be null", result);
        assertEquals("Result length should be 1", 1, result.length);
        assertEquals("Wrapped JsonObject value should be correctly converted",
                Integer.valueOf(42), result[0]);
    }

    /**
     * Tests a more complex scenario where the {@link JsonObject} element contains another
     * {@code JsonObject} as its value (nested JsonObject). The factory should unwrap the nested
     * object until a non‑JsonObject value is reached, then convert it.
     */
    @Test
    public void testNewInstance_WithNestedJsonObjectElements() {
        Resolver resolver = getResolver();

        // Inner-most JsonObject that holds the actual number.
        JsonObject deepest = new JsonObject();
        deepest.setValue(7);

        // Wrapper JsonObject that holds the deepest JsonObject as its value.
        JsonObject wrapper = new JsonObject();
        wrapper.setValue(deepest);

        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[]{wrapper});

        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        Integer[] result = factory.newInstance(null, jObj, resolver);

        assertNotNull("Result should not be null", result);
        assertEquals("Result length should be 1", 1, result.length);
        assertEquals("Nested JsonObject should be unwrapped and converted",
                Integer.valueOf(7), result[0]);
    }

    /**
     * Verifies that {@link ArrayFactory#isObjectFinal()} always returns {@code true}.
     */
    @Test
    public void testIsObjectFinal_AlwaysTrue() {
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        assertTrue("isObjectFinal must always return true", factory.isObjectFinal());
    }

    /**
     * Ensures that {@link ArrayFactory#getType()} returns the exact class supplied to the
     * constructor.
     */
    @Test
    public void testGetType_ReturnsConstructorClass() {
        ArrayFactory<Long[]> factory = new ArrayFactory<>(Long[].class);
        assertEquals("getType should return the class passed to the constructor",
                Long[].class, factory.getType());
    }

    /**
     * Utility method to compare primitive int arrays via JUnit's {@code assertArrayEquals}.
     */
    private static void assertArrayEquals(int[] expected, int[] actual) {
        assertEquals("Array lengths differ", expected.length, actual.length);
        for (int i = 0; i < expected.length; i++) {
            assertEquals("Element at index " + i + " differs", expected[i], actual[i]);
        }
    }
}
