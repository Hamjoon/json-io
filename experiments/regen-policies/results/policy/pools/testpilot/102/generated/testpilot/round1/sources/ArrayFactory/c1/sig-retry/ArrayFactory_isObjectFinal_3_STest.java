package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_isObjectFinal_3_STest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: create an instance of the factory under test.
        // ArrayFactory requires the array class it will handle as a constructor argument.
        // Using Object[].class is sufficient for testing the isObjectFinal() behavior.
        ArrayFactory<Object> factory = new ArrayFactory<>(Object[].class);

        // Act: invoke the method we are testing.
        boolean result = factory.isObjectFinal();

        // Assert: arrays in Java are final, so the factory should report true.
        assertTrue("ArrayFactory.isObjectFinal() should return true for array types", result);
    }
}
