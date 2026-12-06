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
        // The ArrayFactory is expected to handle generic object arrays.
        assertNotNull("Returned type should not be null", type);
        assertTrue("Returned type should be an array class", type.isArray());
        assertEquals("Returned type should be Object[]", Object[].class, type);
    }
}
