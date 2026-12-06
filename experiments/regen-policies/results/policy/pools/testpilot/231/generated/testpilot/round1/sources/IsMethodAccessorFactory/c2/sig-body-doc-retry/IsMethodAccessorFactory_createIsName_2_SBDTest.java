package com.cedarsoftware.io.reflect.factories;

import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_SBDTest {

    @Test
    public void testCreateIsName() {
        // Typical field name
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"));

        // Single‑character field name
        assertEquals("isA", IsMethodAccessorFactory.createIsName("a"));

        // Field name with mixed case
        assertEquals("isMyField", IsMethodAccessorFactory.createIsName("myField"));

        // Field name that already starts with a capital (should still capitalize first char)
        assertEquals("isXyz", IsMethodAccessorFactory.createIsName("Xyz"));

        // Empty string – the current implementation throws StringIndexOutOfBoundsException
        try {
            IsMethodAccessorFactory.createIsName("");
            fail("Expected StringIndexOutOfBoundsException for empty input");
        } catch (StringIndexOutOfBoundsException expected) {
            // expected path
        }

        // Null input – should throw NullPointerException
        try {
            IsMethodAccessorFactory.createIsName(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
