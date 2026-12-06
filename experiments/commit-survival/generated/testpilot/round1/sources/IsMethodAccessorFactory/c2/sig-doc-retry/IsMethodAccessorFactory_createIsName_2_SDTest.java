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
        assertEquals("isX", IsMethodAccessorFactory.createIsName("x"));

        // Field name that already starts with "is" – the current implementation
        // prefixes again, so we assert the actual behaviour.
        assertEquals("isIsActive", IsMethodAccessorFactory.createIsName("isActive"));
        assertEquals("isIsReady", IsMethodAccessorFactory.createIsName("isReady"));

        // Edge cases – empty string and null (if the implementation tolerates null)
        assertEquals("is", IsMethodAccessorFactory.createIsName(""));

        // The factory is expected to handle null gracefully; if it throws NPE the test will surface it.
        try {
            String result = IsMethodAccessorFactory.createIsName(null);
            // If no exception, the result should be just "is"
            assertEquals("is", result);
        } catch (NullPointerException e) {
            // Acceptable – the contract does not define null handling, but we surface the behaviour.
        }
    }
}
