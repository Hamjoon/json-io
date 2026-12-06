package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

public class Injector_getUniqueFieldName_8_STest {

    @Test
    public void testGetUniqueFieldName() {
        // Act: obtain two successive unique field names via the static method
        String firstName = Injector.getUniqueFieldName();
        String secondName = Injector.getUniqueFieldName();

        // Assert: both names are non‑null and distinct
        assertNotNull("First generated field name should not be null", firstName);
        assertNotNull("Second generated field name should not be null", secondName);
        assertNotEquals("Two successive calls must produce different field names", firstName, secondName);
    }
}
