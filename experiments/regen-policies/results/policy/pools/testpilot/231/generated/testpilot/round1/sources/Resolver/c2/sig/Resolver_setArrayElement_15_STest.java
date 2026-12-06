package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_setArrayElement_15_STest {

    @Test
    public void testSetArrayElement() {
        Resolver resolver = new Resolver();

        // Test with an int[] (primitive array)
        int[] intArray = new int[3];
        resolver.setArrayElement(intArray, 0, 7);
        resolver.setArrayElement(intArray, 2, 42);
        assertEquals(7, intArray[0]);
        assertEquals(42, intArray[2]);

        // Test with a String[] (object array)
        String[] strArray = new String[2];
        resolver.setArrayElement(strArray, 1, "hello");
        assertEquals("hello", strArray[1]);

        // Test with a double[] (primitive array with boxing)
        double[] dblArray = new double[1];
        resolver.setArrayElement(dblArray, 0, 3.1415);
        assertEquals(3.1415, dblArray[0], 0.000001);

        // Verify that an out‑of‑bounds index throws the proper exception
        try {
            resolver.setArrayElement(intArray, 5, 99);
            fail("Expected ArrayIndexOutOfBoundsException for index 5");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected exception
        }

        // Verify that a null element can be stored in an object array
        resolver.setArrayElement(strArray, 0, null);
        assertNull(strArray[0]);
    }
}
