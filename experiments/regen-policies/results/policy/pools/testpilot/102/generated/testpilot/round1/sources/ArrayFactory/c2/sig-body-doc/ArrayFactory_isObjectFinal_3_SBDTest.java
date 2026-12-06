package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_isObjectFinal_3_SBDTest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: create an instance of the factory under test
        ArrayFactory factory = new ArrayFactory();

        // Act: invoke the method that should indicate immutability/finality
        boolean result = factory.isObjectFinal();

        // Assert: the contract states that this method must always return true
        assertTrue("ArrayFactory.isObjectFinal() should always return true", result);
    }
}
