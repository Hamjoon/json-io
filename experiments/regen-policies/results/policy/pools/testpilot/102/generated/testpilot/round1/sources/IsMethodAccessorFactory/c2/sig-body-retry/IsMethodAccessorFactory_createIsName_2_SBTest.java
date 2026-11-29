package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_SBTest {

    @Test
    public void testCreateIsName() {
        // Typical lower‑case field name
        assertEquals("isName", IsMethodAccessorFactory.createIsName("name"));

        // Single‑character field name
        assertEquals("isX", IsMethodAccessorFactory.createIsName("x"));

        // Field name where the first character is already uppercase
        assertEquals("isName", IsMethodAccessorFactory.createIsName("Name"));

        // Field name with mixed case after the first character
        assertEquals("isURL", IsMethodAccessorFactory.createIsName("uRL"));

        // Empty string should throw StringIndexOutOfBoundsException
        try {
            IsMethodAccessorFactory.createIsName("");
            fail("Expected StringIndexOutOfBoundsException for empty field name");
        } catch (StringIndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
