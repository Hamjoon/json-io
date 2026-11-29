package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_SBTest {

    @Test
    public void testCreateIsName() {
        // Typical field names
        assertEquals("isField", IsMethodAccessorFactory.createIsName("field"));
        assertEquals("isX", IsMethodAccessorFactory.createIsName("x"));
        assertEquals("isABc", IsMethodAccessorFactory.createIsName("aBc"));
        assertEquals("isNameWithNumbers123", IsMethodAccessorFactory.createIsName("nameWithNumbers123"));

        // Single‑character field name
        assertEquals("isA", IsMethodAccessorFactory.createIsName("a"));

        // Verify that a NullPointerException is thrown for a null argument
        try {
            IsMethodAccessorFactory.createIsName(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected
        }

        // Verify that an empty string causes StringIndexOutOfBoundsException
        try {
            IsMethodAccessorFactory.createIsName("");
            fail("Expected StringIndexOutOfBoundsException for empty string");
        } catch (StringIndexOutOfBoundsException expected) {
            // expected
        }
    }
}
