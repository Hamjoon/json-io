package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_getType_2_SBTest {

    @Test
    public void testGetType() {
        // Arrange: create an ArrayFactory for a known array type
        Class<?> expectedType = String[].class;
        ArrayFactory factory = new ArrayFactory(expectedType);

        // Act: retrieve the type from the factory
        Class<?> actualType = factory.getType();

        // Assert: the returned type must be exactly the one supplied at construction
        assertEquals("ArrayFactory#getType() should return the type it was constructed with",
                     expectedType, actualType);
    }
}
