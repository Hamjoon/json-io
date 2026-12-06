package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_getType_2_STest {

    @Test
    public void testGetType() {
        // Arrange: create an ArrayFactory that is configured for Object[] arrays
        ArrayFactory<Object[]> factory = new ArrayFactory<>(Object[].class);

        // Act
        Class<?> type = factory.getType();

        // Assert
        assertNotNull("Returned type should not be null", type);
        assertTrue("Returned type should be an array class", type.isArray());
        assertEquals("Returned type should be Object[]", Object[].class, type);
    }
}
