package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.lang.reflect.Array;

import static org.junit.Assert.*;

/**
 * Tests for {@link ArrayFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class ArrayFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange – create a JsonObject that contains the size information expected by ArrayFactory.
        JsonObject jsonObject = new JsonObject();
        // The key used by ArrayFactory to obtain the array length is "size".
        jsonObject.put("size", 3);

        // A Resolver – not used by the current implementation but required by the signature.
        Resolver resolver = null; // can be null because the factory does not use it for arrays

        // The factory under test.  The constructor expects the component type of the array.
        ArrayFactory factory = new ArrayFactory(String.class);

        // Act – ask the factory to create a String[] array.
        Object result = factory.newInstance(String[].class, jsonObject, resolver);

        // Assert – the result must be a String[] of length 3.
        assertTrue("Result should be an instance of String[]", result instanceof String[]);
        assertEquals("Array length should match the value supplied by JsonObject",
                3, Array.getLength(result));

        // Verify that the JsonObject actually contains the expected size entry.
        assertTrue("JsonObject should contain the size key", jsonObject.containsKey("size"));
        assertEquals("JsonObject should report the correct size value", 3, jsonObject.get("size"));
    }
}
