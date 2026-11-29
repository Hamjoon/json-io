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
        boolean isFinal = factory.isObjectFinal();

        // Assert
        assertTrue("ArrayFactory.isObjectFinal() should return true, indicating the produced objects are final", isFinal);
    }
}
