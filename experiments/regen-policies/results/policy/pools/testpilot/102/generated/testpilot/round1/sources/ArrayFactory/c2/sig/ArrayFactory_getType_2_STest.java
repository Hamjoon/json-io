package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_getType_2_STest {

    @Test
    public void testGetType() {
        // Arrange
        ArrayFactory factory = new ArrayFactory();

        // Act
        Class<?> type = factory.getType();

        // Assert
        // The factory should report the type it creates – an Object array.
        assertEquals("ArrayFactory should return Object[].class as its type", Object[].class, type);
        // Additionally, verify that the returned class is indeed an array type.
        assertTrue("Returned type should be an array", type.isArray());
    }
}
