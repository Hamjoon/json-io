package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_isObjectFinal_3_SBTest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: create an instance of the factory under test.
        // ArrayFactory is generic and its constructor requires the target array class.
        // For the purpose of this test any array class will do; we use Object[].
        ArrayFactory<Object> factory = new ArrayFactory<>(Object[].class);

        // Act: invoke the method.
        boolean result = factory.isObjectFinal();

        // Assert: the method is specified to always return true.
        assertTrue("ArrayFactory.isObjectFinal() should return true", result);
    }
}
