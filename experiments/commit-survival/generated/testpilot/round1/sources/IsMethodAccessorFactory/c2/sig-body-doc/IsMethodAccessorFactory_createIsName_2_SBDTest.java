package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_SBDTest {

    @Test
    public void testCreateIsName() {
        // Typical field name
        assertEquals("isName", IsMethodAccessorFactory.createIsName("name"));

        // Single‑character field name
        assertEquals("isX", IsMethodAccessorFactory.createIsName("x"));

        // Field name where the rest of the string has mixed case
        assertEquals("isURL", IsMethodAccessorFactory.createIsName("uRL"));

        // Field name that already starts with an uppercase letter
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("Active"));

        // Empty string should result in an exception (charAt(0) is illegal)
        try {
            IsMethodAccessorFactory.createIsName("");
            fail("Expected StringIndexOutOfBoundsException for empty field name");
        } catch (StringIndexOutOfBoundsException expected) {
            // expected exception – test passes
        }
    }
}
