package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test class for {@link ArrayFactory#isObjectFinal()}.
 */
public class ArrayFactory_isObjectFinal_3_SDTest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: create a factory for an array type (e.g., Object[])
        ArrayFactory<Object[]> factory = new ArrayFactory<>(Object[].class);

        // Act
        boolean result = factory.isObjectFinal();

        // Assert
        assertTrue("ArrayFactory should report the object as final (arrays are final in Java)", result);
    }
}
