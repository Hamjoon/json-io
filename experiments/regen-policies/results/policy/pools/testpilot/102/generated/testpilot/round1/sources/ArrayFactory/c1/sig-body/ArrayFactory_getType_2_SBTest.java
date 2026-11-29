package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_getType_2_SBTest {

    @Test
    public void testGetType() {
        // Test with a primitive array type
        ArrayFactory intArrayFactory = new ArrayFactory(int[].class);
        assertEquals("ArrayFactory should return the primitive array type it was constructed with",
                     int[].class, intArrayFactory.getType());

        // Test with an object array type
        ArrayFactory stringArrayFactory = new ArrayFactory(String[].class);
        assertEquals("ArrayFactory should return the object array type it was constructed with",
                     String[].class, stringArrayFactory.getType());
    }
}
