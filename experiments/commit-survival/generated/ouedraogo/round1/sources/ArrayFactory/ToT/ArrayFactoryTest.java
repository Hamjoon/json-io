package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Array;

import static org.junit.Assert.*;

public class ArrayFactoryTest {

    /** Helper to obtain a real Resolver instance from JsonReader (no mocking). */
    private Resolver getResolver() {
        JsonReader reader = new JsonReader(new ByteArrayInputStream(new byte[0]), new ReadOptions());
        return reader.getResolver();
    }

    /** Test that a JsonObject with a null JSON‑array results in a null target. */
    @Test
    public void testNewInstance_nullJsonArray_returnsNullTarget() {
        Resolver resolver = getResolver();

        JsonObject jObj = new JsonObject();
        jObj.setJsonArray(null);               // simulate missing array

        ArrayFactory<int[]> factory = new ArrayFactory<>(int[].class);
        int[] result = factory.newInstance(int[].class, jObj, resolver);

        assertNull("Result should be null when JsonObject contains a null array", result);
        // The JsonObject's target should also be null (the implementation calls jObj.setTarget(null))
        // Using reflection because setTarget/getTarget are not part of the public API listed.
        try {
            java.lang.reflect.Method getTarget = JsonObject.class.getDeclaredMethod("getTarget");
            getTarget.setAccessible(true);
            assertNull("JsonObject target must be null", getTarget.invoke(jObj));
        } catch (Exception e) {
            fail("Reflection failed while checking JsonObject target: " + e);
        }
    }

    /** Test conversion of boxed numbers into a primitive‑int array. */
    @Test
    public void testNewInstance_primitiveIntArray_convertsValues() {
        Resolver resolver = getResolver();

        JsonObject jObj = new JsonObject();
        // JsonArray contains a Long that must be converted to int
        jObj.setJsonArray(new Object[]{Long.valueOf(42L)});

        ArrayFactory<int[]> factory = new ArrayFactory<>(int[].class);
        int[] result = factory.newInstance(int[].class, jObj, resolver);

        assertNotNull("Resulting array must not be null", result);
        assertEquals("Array length must be 1", 1, result.length);
        assertEquals("Converted value must be 42", 42, result[0]);
    }

    /** Test handling of a value that initially cannot be stored directly into the array
     *  (causes IllegalArgumentException) and is then converted by the fallback logic. */
    @Test
    public void testNewInstance_fallbackConversion_usedWhenArraySetFails() {
        Resolver resolver = getResolver();

        JsonObject jObj = new JsonObject();
        // Component type is int, but we give a String that cannot be set directly.
        jObj.setJsonArray(new Object[]{"123"});

        ArrayFactory<int[]> factory = new ArrayFactory<>(int[].class);
        int[] result = factory.newInstance(int[].class, jObj, resolver);

        assertNotNull(result);
        assertEquals(1, result.length);
        // The fallback conversion should turn the String "123" into the int 123
        assertEquals(123, result[0]);
    }

    /** Test that getType() returns the exact Class instance supplied to the factory. */
    @Test
    public void testGetType_returnsSuppliedClass() {
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        assertEquals("getType() must return the class passed to the constructor",
                String[].class, factory.getType());
    }

    /** Test that isObjectFinal() always returns true (strings are immutable). */
    @Test
    public void testIsObjectFinal_alwaysTrue() {
        ArrayFactory<Object> factory = new ArrayFactory<>(Object[].class);
        assertTrue("isObjectFinal() should always return true", factory.isObjectFinal());
    }
}
