package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_STest {

    @Test
    public void testCreateIsName() {
        // Simple field name – should be prefixed with "is" and capitalised
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"));
        // Already capitalised – still prefixed with "is" and first letter lower‑cased
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("Active"));
        // Field name already starts with "is" and follows JavaBean convention – should be returned unchanged
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("isActive"));
        // Another typical boolean field
        assertEquals("isValid", IsMethodAccessorFactory.createIsName("valid"));
        // Empty string – edge case, just returns the prefix
        assertEquals("is", IsMethodAccessorFactory.createIsName(""));
    }
}
