package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_SBTest {

    @Test
    public void testCreateIsName() {
        // Normal cases
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"));
        assertEquals("isReady", IsMethodAccessorFactory.createIsName("ready"));
        assertEquals("isA", IsMethodAccessorFactory.createIsName("a"));
        assertEquals("isIsReady", IsMethodAccessorFactory.createIsName("isReady")); // already starts with "is"

        // Edge case: empty string should throw StringIndexOutOfBoundsException
        try {
            IsMethodAccessorFactory.createIsName("");
            fail("Expected StringIndexOutOfBoundsException for empty field name");
        } catch (StringIndexOutOfBoundsException e) {
            // expected exception
        }

        // Edge case: first character already uppercase
        assertEquals("isURL", IsMethodAccessorFactory.createIsName("URL"));
    }
}
