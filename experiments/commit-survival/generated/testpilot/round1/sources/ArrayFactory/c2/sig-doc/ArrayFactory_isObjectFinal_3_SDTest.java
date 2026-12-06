package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_isObjectFinal_3_SDTest {

    @Test
    public void testIsObjectFinal() {
        // Arrange
        ArrayFactory factory = new ArrayFactory();

        // Act
        boolean result = factory.isObjectFinal();

        // Assert
        assertTrue("ArrayFactory.isObjectFinal() should return true because array classes are final in Java", result);
    }
}
