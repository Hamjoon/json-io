package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_isObjectFinal_3_SBDTest {

    @Test
    public void testIsObjectFinal() {
        // Arrange
        // ArrayFactory requires a Class argument in its constructor.
        // Use Object.class as a generic placeholder type.
        ArrayFactory<Object> factory = new ArrayFactory<>(Object.class);

        // Act
        boolean result = factory.isObjectFinal();

        // Assert
        assertTrue("ArrayFactory.isObjectFinal() should return true", result);
    }
}
