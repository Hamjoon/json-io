package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.StackTraceElementFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class StackTraceElementFactory_isObjectFinal_2_SBTest {

    @Test
    public void testIsObjectFinal() {
        // Arrange
        StackTraceElementFactory factory = new StackTraceElementFactory();

        // Act
        boolean result = factory.isObjectFinal();

        // Assert
        assertTrue("StackTraceElementFactory.isObjectFinal() should return true", result);
    }
}
