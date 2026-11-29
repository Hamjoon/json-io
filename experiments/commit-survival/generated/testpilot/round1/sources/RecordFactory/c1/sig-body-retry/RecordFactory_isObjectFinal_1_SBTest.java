package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class RecordFactory_isObjectFinal_1_SBTest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: obtain the singleton instance of RecordFactory
        RecordFactory factory = RecordFactory.INSTANCE;

        // Act: invoke the method under test
        boolean result = factory.isObjectFinal();

        // Assert: the method should always return true
        assertTrue("RecordFactory.isObjectFinal() should return true", result);
    }
}
