package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_STest {

    @Test
    public void testCreateIsName() {
        // null and empty input should return null
        assertNull(IsMethodAccessorFactory.createIsName(null));
        assertNull(IsMethodAccessorFactory.createIsName(""));

        // regular field name – first letter capitalised and prefixed with "is"
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"));
        assertEquals("isEnabled", IsMethodAccessorFactory.createIsName("enabled"));
        assertEquals("isX", IsMethodAccessorFactory.createIsName("x"));

        // field name already starts with "is" followed by an upper‑case letter – should be returned unchanged
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("isActive"));
        assertEquals("isReady", IsMethodAccessorFactory.createIsName("isReady"));

        // field name starts with "is" but not followed by an upper‑case letter – treat as normal name
        assertEquals("isIsolated", IsMethodAccessorFactory.createIsName("isolated"));
        assertEquals("isIs", IsMethodAccessorFactory.createIsName("is"));
    }
}
