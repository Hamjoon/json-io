package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_STest {

    @Test
    public void testCreateIsName() {
        // Standard field name – should be prefixed with "is" and capitalised.
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"));
        assertEquals("isEnabled", IsMethodAccessorFactory.createIsName("enabled"));
        assertEquals("isReady", IsMethodAccessorFactory.createIsName("ready"));

        // Field name already starts with "is" followed by an upper‑case letter – should be returned unchanged.
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("isActive"));
        assertEquals("isReady", IsMethodAccessorFactory.createIsName("isReady"));

        // Field name starts with "is" but the next character is lower‑case – should still be prefixed.
        // This mirrors the typical JavaBeans rule where only an upper‑case after "is" is considered a boolean getter.
        assertEquals("isIsolated", IsMethodAccessorFactory.createIsName("isolated"));
        assertEquals("isIs", IsMethodAccessorFactory.createIsName("is"));
    }
}
