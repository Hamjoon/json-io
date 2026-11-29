package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_isObjectFinal_3_SDTest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: create an instance of the factory under test
        ArrayFactory factory = new ArrayFactory();

        // Act: invoke the method we are testing
        boolean result = factory.isObjectFinal();

        // Assert: the method should always return true because arrays are immutable/final in this context
        assertTrue("ArrayFactory.isObjectFinal() should return true", result);
    }
}
