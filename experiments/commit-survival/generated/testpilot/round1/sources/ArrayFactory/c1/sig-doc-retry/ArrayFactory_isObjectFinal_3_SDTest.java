package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ArrayFactory#isObjectFinal()}.
 */
public class ArrayFactory_isObjectFinal_3_SDTest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: ArrayFactory requires the component type of the array.
        // Using Object[].class (an array class) satisfies the generic requirement.
        ArrayFactory<Object[]> factory = new ArrayFactory<>(Object[].class);

        // Act
        boolean result = factory.isObjectFinal();

        // Assert
        assertTrue("ArrayFactory.isObjectFinal() should return true because array classes are final", result);
    }
}
