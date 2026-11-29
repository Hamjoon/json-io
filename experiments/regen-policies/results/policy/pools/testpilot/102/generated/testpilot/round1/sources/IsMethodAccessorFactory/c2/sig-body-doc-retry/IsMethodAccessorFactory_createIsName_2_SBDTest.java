package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;

import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_SBDTest {

    @Test
    public void testCreateIsNameTypical() {
        // Typical field names
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"));
        assertEquals("isEnabled", IsMethodAccessorFactory.createIsName("enabled"));
        assertEquals("isX", IsMethodAccessorFactory.createIsName("x"));
        assertEquals("isURL", IsMethodAccessorFactory.createIsName("uRL")); // first char upper‑cased, rest unchanged

        // Field name already starts with uppercase
        assertEquals("isName", IsMethodAccessorFactory.createIsName("Name"));

        // Single character lower case
        assertEquals("isA", IsMethodAccessorFactory.createIsName("a"));
    }

    @Test
    public void testCreateIsNameEmptyStringThrows() {
        // The current implementation does not support empty strings and throws an
        // IndexOutOfBoundsException. Verify that this exception is indeed thrown.
        assertThrows(IndexOutOfBoundsException.class,
                () -> IsMethodAccessorFactory.createIsName(""));
    }
}
