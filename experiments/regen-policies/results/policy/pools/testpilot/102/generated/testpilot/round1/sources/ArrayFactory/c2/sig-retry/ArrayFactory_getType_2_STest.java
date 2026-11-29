package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_getType_2_STest {

    @Test
    public void testGetType() {
        // Arrange – the ArrayFactory requires the component type (the class of the array it creates)
        ArrayFactory<Object[]> factory = new ArrayFactory<>(Object[].class);

        // Act
        Class<?> type = factory.getType();

        // Assert
        // The factory should report the exact type it was constructed with – an Object array.
        assertEquals("ArrayFactory should return Object[].class as its type",
                     Object[].class, type);
        // Additionally, verify that the returned class is indeed an array type.
        assertTrue("Returned type should be an array", type.isArray());
    }
}
