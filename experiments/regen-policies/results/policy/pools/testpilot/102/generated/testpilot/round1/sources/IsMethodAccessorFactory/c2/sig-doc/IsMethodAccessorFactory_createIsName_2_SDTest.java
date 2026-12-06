package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_SDTest {

    @Test
    public void testCreateIsName() {
        // typical boolean field name
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"));

        // field name already starts with a capital letter
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("Active"));

        // field name that already begins with "is"
        // the factory should not duplicate the prefix
        assertEquals("isRunning", IsMethodAccessorFactory.createIsName("running"));
        assertEquals("isIsolated", IsMethodAccessorFactory.createIsName("isolated"));

        // empty string should yield just the prefix
        assertEquals("is", IsMethodAccessorFactory.createIsName(""));

        // null input – the method is expected to throw a NullPointerException
        try {
            IsMethodAccessorFactory.createIsName(null);
            fail("Expected NullPointerException for null field name");
        } catch (NullPointerException ignored) {
            // expected
        }
    }
}
