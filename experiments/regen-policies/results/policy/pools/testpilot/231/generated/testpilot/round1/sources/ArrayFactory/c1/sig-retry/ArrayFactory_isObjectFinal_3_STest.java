package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_isObjectFinal_3_STest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: create an instance of the factory under test.
        // ArrayFactory requires the component class of the array it will handle.
        // Using Object[].class is a safe generic choice for the test.
        ArrayFactory<Object[]> factory = new ArrayFactory<>(Object[].class);

        // Act: invoke the method we want to verify.
        boolean isFinal = factory.isObjectFinal();

        // Assert: array classes are final in Java, so the factory should report true.
        assertTrue("ArrayFactory.isObjectFinal() should return true because array classes are final", isFinal);
    }
}
