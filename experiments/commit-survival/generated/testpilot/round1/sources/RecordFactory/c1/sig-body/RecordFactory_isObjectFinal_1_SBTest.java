package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.RecordFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class RecordFactory_isObjectFinal_1_SBTest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: create an instance of RecordFactory
        RecordFactory factory = new RecordFactory();

        // Act: invoke the method under test
        boolean result = factory.isObjectFinal();

        // Assert: the method should always return true
        assertTrue("RecordFactory.isObjectFinal() should return true", result);
    }
}
