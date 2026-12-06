package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_isObjectFinal_3_SDTest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: ArrayFactory requires the component class of the array it will handle.
        // Using Object.class is safe for this generic test.
        ArrayFactory<Object> factory = new ArrayFactory<>(Object.class);

        // Act
        boolean result = factory.isObjectFinal();

        // Assert
        assertTrue("ArrayFactory.isObjectFinal() should return true because array classes are final in Java", result);
    }
}
