package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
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

        // Empty string – expect it to return just "is" (no exception, as per implementation)
        assertEquals("is", IsMethodAccessorFactory.createIsName(""));

        // Null input – should throw NullPointerException
        try {
            IsMethodAccessorFactory.createIsName(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
