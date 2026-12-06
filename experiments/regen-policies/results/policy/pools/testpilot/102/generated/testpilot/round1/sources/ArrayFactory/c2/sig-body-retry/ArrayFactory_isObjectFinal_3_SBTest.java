package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_isObjectFinal_3_SBTest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: create an instance of the factory under test.
        // ArrayFactory is generic and requires a Class argument in its constructor.
        // The specific type does not affect the behavior of isObjectFinal(),
        // so we can safely use Object.class.
        ArrayFactory<Object> factory = new ArrayFactory<>(Object.class);

        // Act: invoke the method under test.
        boolean result = factory.isObjectFinal();

        // Assert: the method should always return true.
        assertTrue("ArrayFactory.isObjectFinal() should return true", result);
    }
}
