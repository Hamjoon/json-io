package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.ArrayFactory;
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
        // The ArrayFactory is expected to report that it creates Object[] instances.
        assertEquals("ArrayFactory#getType() should return Object[].class", Object[].class, type);
    }
}
