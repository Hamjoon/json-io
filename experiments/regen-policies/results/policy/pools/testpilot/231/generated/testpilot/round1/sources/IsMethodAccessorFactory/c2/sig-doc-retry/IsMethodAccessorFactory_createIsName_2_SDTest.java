package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_SDTest {

    @Test
    public void testCreateIsName() {
        // Simple field name – should be prefixed with "is" and capitalised
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"));
        assertEquals("isEnabled", IsMethodAccessorFactory.createIsName("enabled"));
        assertEquals("isReady", IsMethodAccessorFactory.createIsName("ready"));

        // Field name already starts with "is" followed by an upper‑case letter – the current
        // implementation still prefixes "is" (it does not treat this as a special case)
        assertEquals("isIsActive", IsMethodAccessorFactory.createIsName("isActive"));
        assertEquals("isIsEnabled", IsMethodAccessorFactory.createIsName("isEnabled"));

        // Field name starts with "is" but the next character is lower‑case – should still be prefixed
        // (the implementation treats this as a normal field name)
        assertEquals("isIsvalid", IsMethodAccessorFactory.createIsName("isvalid"));
        assertEquals("isIsready", IsMethodAccessorFactory.createIsName("isready"));

        // Empty string – should simply return "is"
        assertEquals("is", IsMethodAccessorFactory.createIsName(""));

        // Null input – the contract of the method in the library is to throw NPE
        try {
            IsMethodAccessorFactory.createIsName(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException ignored) {
            // expected
        }
    }
}
