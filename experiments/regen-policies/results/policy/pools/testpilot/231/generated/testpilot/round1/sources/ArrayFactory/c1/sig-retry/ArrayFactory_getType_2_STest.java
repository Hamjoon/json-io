package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_getType_2_STest {

    @Test
    public void testGetType() {
        // Arrange
        // The ArrayFactory constructor expects the array class it will produce.
        // For the default behaviour we use Object[].class.
        ArrayFactory<Object[]> factory = new ArrayFactory<>(Object[].class);

        // Act
        Class<?> type = factory.getType();

        // Assert
        // The factory should report an array type.
        assertNotNull("getType() should not return null", type);
        assertTrue("Returned type should be an array", type.isArray());

        // Verify that the component type is Object.
        assertEquals("Component type should be Object", Object.class, type.getComponentType());

        // Ensure the exact class matches Object[].class for completeness.
        assertEquals("Expected type to be Object[].class", Object[].class, type);
    }
}
