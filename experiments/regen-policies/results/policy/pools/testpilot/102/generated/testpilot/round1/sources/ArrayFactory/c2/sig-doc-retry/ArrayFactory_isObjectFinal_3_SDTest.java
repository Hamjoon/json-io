package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_isObjectFinal_3_SDTest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: create an instance of the factory under test.
        // ArrayFactory is generic and its constructor requires the target array class.
        // Using Object[].class satisfies the requirement for a generic array type.
        ArrayFactory<Object> factory = new ArrayFactory<>(Object[].class);

        // Act: invoke the method we are testing.
        boolean result = factory.isObjectFinal();

        // Assert: the method should always return true because arrays are immutable/final in this context.
        assertTrue("ArrayFactory.isObjectFinal() should return true", result);
    }
}
