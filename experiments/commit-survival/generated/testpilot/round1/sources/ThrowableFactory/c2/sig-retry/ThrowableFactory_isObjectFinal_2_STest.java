package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThrowableFactory_isObjectFinal_2_STest {

    @Test
    public void testIsObjectFinal() {
        // Arrange
        ThrowableFactory factory = new ThrowableFactory();

        // Act
        boolean result = factory.isObjectFinal();

        // Assert
        // According to json-io's implementation, ThrowableFactory reports the object as not final.
        assertFalse("ThrowableFactory.isObjectFinal() should return false", result);
    }
}
