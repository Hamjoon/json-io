package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_SBTest {

    @Test
    public void testCreateIsName() {
        // Normal cases
        assertEquals("isName", IsMethodAccessorFactory.createIsName("name"));
        assertEquals("isX", IsMethodAccessorFactory.createIsName("x"));
        assertEquals("isURL", IsMethodAccessorFactory.createIsName("uRL"));
        assertEquals("isA", IsMethodAccessorFactory.createIsName("a"));
        assertEquals("isCamelCase", IsMethodAccessorFactory.createIsName("camelCase"));

        // Edge case: empty string should throw StringIndexOutOfBoundsException
        try {
            IsMethodAccessorFactory.createIsName("");
            fail("Expected StringIndexOutOfBoundsException for empty string");
        } catch (StringIndexOutOfBoundsException e) {
            // expected
        }

        // Edge case: null should throw NullPointerException
        try {
            IsMethodAccessorFactory.createIsName(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
