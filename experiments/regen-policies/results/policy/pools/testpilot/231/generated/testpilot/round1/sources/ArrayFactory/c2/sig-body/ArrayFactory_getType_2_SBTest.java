package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_getType_2_SBTest {

    @Test
    public void testGetType() {
        // Test with a primitive array type
        ArrayFactory primitiveArrayFactory = new ArrayFactory(int[].class);
        assertEquals("The type returned should match the primitive array class supplied to the constructor.",
                     int[].class, primitiveArrayFactory.getType());

        // Test with an object array type
        ArrayFactory objectArrayFactory = new ArrayFactory(String[].class);
        assertEquals("The type returned should match the object array class supplied to the constructor.",
                     String[].class, objectArrayFactory.getType());

        // Test with a multi‑dimensional array type
        ArrayFactory multiDimArrayFactory = new ArrayFactory(double[][].class);
        assertEquals("The type returned should match the multi‑dimensional array class supplied to the constructor.",
                     double[][].class, multiDimArrayFactory.getType());
    }
}
