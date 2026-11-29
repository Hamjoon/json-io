package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_isObjectFinal_3_SDTest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: create an instance of the factory under test.
        // The ArrayFactory constructor requires the component type class.
        ArrayFactory<Object> factory = new ArrayFactory<>(Object.class);

        // Act: invoke the method that determines if the produced object is final
        boolean result = factory.isObjectFinal();

        // Assert: arrays in Java are final types, so the factory should report true
        assertTrue("ArrayFactory.isObjectFinal() should return true for array objects", result);
    }
}
