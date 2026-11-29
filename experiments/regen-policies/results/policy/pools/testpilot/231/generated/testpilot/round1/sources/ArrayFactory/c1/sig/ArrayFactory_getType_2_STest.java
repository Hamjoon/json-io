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
        // The factory should report an array type.
        assertNotNull("getType() should not return null", type);
        assertTrue("Returned type should be an array", type.isArray());

        // For the default ArrayFactory in json‑io the expected type is Object[].
        // Verify that the component type is Object.
        assertEquals("Component type should be Object", Object.class, type.getComponentType());

        // Additionally, ensure the exact class matches Object[].class for completeness.
        assertEquals("Expected type to be Object[].class", Object[].class, type);
    }
}
