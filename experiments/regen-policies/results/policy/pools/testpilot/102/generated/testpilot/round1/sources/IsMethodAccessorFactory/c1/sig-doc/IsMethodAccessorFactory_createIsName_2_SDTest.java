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
        assertEquals("isURL", IsMethodAccessorFactory.createIsName("URL"));

        // Empty string – the method should simply prepend "is"
        assertEquals("is", IsMethodAccessorFactory.createIsName(""));

        // Null argument – the contract of the method is to throw NPE
        try {
            IsMethodAccessorFactory.createIsName(null);
            fail("Expected NullPointerException for null field name");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
