package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_getType_2_STest {

    @Test
    public void testGetType() {
        // Arrange: ArrayFactory requires the component type in its constructor.
        ArrayFactory<Object> factory = new ArrayFactory<>(Object[].class);

        // Act
        Class<?> type = factory.getType();

        // Assert
        assertEquals("ArrayFactory#getType() should return Object[].class",
                     Object[].class, type);
    }
}
