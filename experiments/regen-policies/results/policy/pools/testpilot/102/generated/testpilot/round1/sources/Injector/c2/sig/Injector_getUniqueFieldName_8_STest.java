package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

public class Injector_getUniqueFieldName_8_STest {

    @Test
    public void testGetUniqueFieldName() {
        // Arrange: create a fresh Injector instance
        Injector injector = new Injector();

        // Act: obtain two successive unique field names
        String firstName = injector.getUniqueFieldName();
        String secondName = injector.getUniqueFieldName();

        // Assert: both names are non‑null and distinct
        assertNotNull("First generated field name should not be null", firstName);
        assertNotNull("Second generated field name should not be null", secondName);
        assertNotEquals("Two successive calls must produce different field names", firstName, secondName);
    }
}
