package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_isObjectFinal_3_SBTest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: ArrayFactory requires a Class argument in its constructor.
        // Using Object.class is safe because the test only cares about the
        // isObjectFinal() method, which does not depend on the specific type.
        ArrayFactory<Object> factory = new ArrayFactory<>(Object.class);

        // Act
        boolean result = factory.isObjectFinal();

        // Assert
        assertTrue("ArrayFactory.isObjectFinal() should return true", result);
    }
}
