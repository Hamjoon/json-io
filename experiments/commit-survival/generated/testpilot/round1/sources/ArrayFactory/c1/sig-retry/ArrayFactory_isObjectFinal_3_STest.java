package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_isObjectFinal_3_STest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: create an instance of the factory under test.
        // ArrayFactory is generic and requires the array class to be supplied.
        ArrayFactory<Object[]> factory = new ArrayFactory<>(Object[].class);

        // Act: invoke the method we are testing.
        boolean isFinal = factory.isObjectFinal();

        // Assert: array classes are final in Java, so the factory should report true.
        assertTrue("ArrayFactory.isObjectFinal() should return true for array types", isFinal);
    }
}
