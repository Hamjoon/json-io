package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_isObjectFinal_3_STest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: create an instance of the factory under test.
        // ArrayFactory<T> requires the Class<T> of the type it will handle.
        // For this test we use an Object array type.
        ArrayFactory<Object[]> factory = new ArrayFactory<>(Object[].class);

        // Act: invoke the method we are testing.
        boolean result = factory.isObjectFinal();

        // Assert: arrays are final types in Java, the factory should report true.
        assertTrue("ArrayFactory.isObjectFinal() should return true for array types", result);
    }
}
