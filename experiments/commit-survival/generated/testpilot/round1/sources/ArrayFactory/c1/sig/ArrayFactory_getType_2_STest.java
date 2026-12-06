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
        // The ArrayFactory is expected to produce generic Object arrays.
        assertEquals("ArrayFactory#getType() should return Object[].class", Object[].class, type);
        // Additionally verify that the returned class is indeed an array type.
        assertTrue("Returned class must be an array", type.isArray());
        // And that its component type is java.lang.Object.
        assertEquals("Component type of the array should be Object", Object.class, type.getComponentType());
    }
}
