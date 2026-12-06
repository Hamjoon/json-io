package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_SDTest {

    @Test
    public void testCreateIsName() {
        // Typical lower‑case field name
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"));

        // Field name already starts with an upper‑case letter
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("Active"));

        // Empty field name – should just return the prefix
        assertEquals("is", IsMethodAccessorFactory.createIsName(""));

        // Null field name – expect a NullPointerException
        try {
            IsMethodAccessorFactory.createIsName(null);
            fail("Expected NullPointerException for null field name");
        } catch (NullPointerException expected) {
            // test passes
        }
    }
}
