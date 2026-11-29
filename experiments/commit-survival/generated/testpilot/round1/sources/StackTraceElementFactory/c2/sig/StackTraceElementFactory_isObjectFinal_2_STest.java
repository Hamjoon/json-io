package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.StackTraceElementFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class StackTraceElementFactory_isObjectFinal_2_STest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: create an instance of the factory under test
        StackTraceElementFactory factory = new StackTraceElementFactory();

        // Act: invoke the method we are testing
        boolean result = factory.isObjectFinal();

        // Assert: StackTraceElement is a final class, so the factory should report true
        assertTrue("StackTraceElementFactory.isObjectFinal() should return true for final classes", result);
    }
}
