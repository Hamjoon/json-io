package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_isObjectFinal_3_STest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: create an instance of the factory under test
        ArrayFactory factory = new ArrayFactory();

        // Act: invoke the method we want to verify
        boolean isFinal = factory.isObjectFinal();

        // Assert: array classes are final in Java, so the factory should report true
        assertTrue("ArrayFactory.isObjectFinal() should return true because array classes are final", isFinal);
    }
}
