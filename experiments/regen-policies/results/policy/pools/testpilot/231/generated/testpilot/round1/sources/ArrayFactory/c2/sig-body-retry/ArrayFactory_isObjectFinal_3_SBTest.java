package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_isObjectFinal_3_SBTest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: create an instance of the factory under test.
        // ArrayFactory is generic and requires the component type class in its constructor.
        ArrayFactory<Object> factory = new ArrayFactory<>(Object.class);

        // Act: invoke the method under test.
        boolean result = factory.isObjectFinal();

        // Assert: the method should always return true.
        assertTrue("ArrayFactory.isObjectFinal() should return true", result);
    }
}
