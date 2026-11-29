package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class RecordFactory_isObjectFinal_1_STest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: obtain the singleton instance of RecordFactory
        RecordFactory factory = RecordFactory.INSTANCE;   // use the public singleton

        // Act: invoke the method under test
        boolean result = factory.isObjectFinal();

        // Assert: the factory should report that the objects it creates are final
        assertTrue("RecordFactory.isObjectFinal() should return true for record types", result);
    }
}
