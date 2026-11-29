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
        // The ArrayFactory is expected to create generic Object arrays,
        // therefore its type should be Object[].class.
        assertEquals("ArrayFactory#getType() should return Object[].class", Object[].class, type);
    }
}
