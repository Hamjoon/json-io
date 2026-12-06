package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.StackTraceElementFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class StackTraceElementFactory_isObjectFinal_2_STest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: create the factory instance
        StackTraceElementFactory factory = new StackTraceElementFactory();

        // Act: invoke the method under test
        boolean result = factory.isObjectFinal();

        // Assert: StackTraceElement objects are immutable, so the factory should report them as final
        assertTrue("StackTraceElementFactory.isObjectFinal() should return true for immutable StackTraceElement objects", result);
    }
}
