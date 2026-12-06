package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_getType_2_SBTest {

    @Test
    public void testGetType() {
        // Create factories for different array types
        ArrayFactory stringArrayFactory = new ArrayFactory(String[].class);
        ArrayFactory intArrayFactory = new ArrayFactory(int[].class);

        // Verify that getType() returns the exact Class object supplied to the constructor
        assertEquals("The type should be String[]", String[].class, stringArrayFactory.getType());
        assertEquals("The type should be int[]", int[].class, intArrayFactory.getType());

        // Additional sanity checks: the returned Class objects must represent array types
        assertTrue("String[] should be an array type", stringArrayFactory.getType().isArray());
        assertTrue("int[] should be an array type", intArrayFactory.getType().isArray());
    }
}
