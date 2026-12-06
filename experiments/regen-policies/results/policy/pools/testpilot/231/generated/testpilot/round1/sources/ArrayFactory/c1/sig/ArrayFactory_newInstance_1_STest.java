package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ArrayFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class ArrayFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Prepare a JsonObject that mimics the structure produced by JsonReader for an array.
        JsonObject jObj = new JsonObject();
        List<Object> values = new ArrayList<>();
        values.add(1);          // Integer value
        values.add(2);          // Integer value
        jObj.put("value", values);

        // Create a Resolver mock that simply returns the supplied object unchanged.
        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.resolve(Mockito.any())).thenAnswer(invocation -> invocation.getArgument(0));

        // ----- Test with a reference‑type array (Integer[]) -----
        Integer[] resultRef = new ArrayFactory().newInstance(Integer[].class, jObj, resolver);
        assertNotNull("Resulting array should not be null", resultRef);
        assertEquals("Array length should match the number of JSON elements", 2, resultRef.length);
        assertEquals("First element should be 1", Integer.valueOf(1), resultRef[0]);
        assertEquals("Second element should be 2", Integer.valueOf(2), resultRef[1]);

        // ----- Test with a primitive array (int[]) -----
        int[] resultPrim = new ArrayFactory().newInstance(int[].class, jObj, resolver);
        assertNotNull("Resulting primitive array should not be null", resultPrim);
        assertEquals("Primitive array length should match the number of JSON elements", 2, resultPrim.length);
        assertEquals("First primitive element should be 1", 1, resultPrim[0]);
        assertEquals("Second primitive element should be 2", 2, resultPrim[1]);
    }
}
