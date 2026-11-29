package com.cedarsoftware.io.reflect.factories;

import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_SBTest {

    @Test
    public void testCreateIsName() {
        // Normal cases
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"));
        assertEquals("isReady", IsMethodAccessorFactory.createIsName("ready"));
        assertEquals("isA", IsMethodAccessorFactory.createIsName("a"));
        // Already starts with "is" – should be returned unchanged
        assertEquals("isReady", IsMethodAccessorFactory.createIsName("isReady"));

        // Edge case: empty string – the factory returns just the prefix "is"
        assertEquals("is", IsMethodAccessorFactory.createIsName(""));

        // Edge case: first character already uppercase
        assertEquals("isURL", IsMethodAccessorFactory.createIsName("URL"));
    }
}
