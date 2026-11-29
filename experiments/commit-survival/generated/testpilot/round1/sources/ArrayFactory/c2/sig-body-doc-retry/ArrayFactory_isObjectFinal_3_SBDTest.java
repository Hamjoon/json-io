package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_isObjectFinal_3_SBDTest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: create an instance of the factory under test.
        // ArrayFactory is generic and its constructor requires a Class argument.
        // Using Object.class is sufficient for the purpose of this test.
        ArrayFactory<Object> factory = new ArrayFactory<>(Object.class);

        // Act: invoke the method that should indicate immutability/finality.
        boolean result = factory.isObjectFinal();

        // Assert: the contract states that this method must always return true.
        assertTrue("ArrayFactory.isObjectFinal() should always return true", result);
    }
}
