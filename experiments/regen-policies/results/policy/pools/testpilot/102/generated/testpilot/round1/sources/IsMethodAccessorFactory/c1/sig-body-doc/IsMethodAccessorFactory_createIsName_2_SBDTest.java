package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_SBDTest {

    @Test
    public void testCreateIsName() {
        // Normal cases
        assertEquals("isFoo", IsMethodAccessorFactory.createIsName("foo"));
        assertEquals("isBar", IsMethodAccessorFactory.createIsName("Bar"));
        assertEquals("isX",   IsMethodAccessorFactory.createIsName("x"));
        assertEquals("isA",   IsMethodAccessorFactory.createIsName("a"));
        assertEquals("isZ",   IsMethodAccessorFactory.createIsName("z"));

        // Edge case: empty string should throw StringIndexOutOfBoundsException
        try {
            IsMethodAccessorFactory.createIsName("");
            fail("Expected StringIndexOutOfBoundsException for empty field name");
        } catch (StringIndexOutOfBoundsException expected) {
            // expected exception
        }

        // Edge case: null should throw NullPointerException
        try {
            IsMethodAccessorFactory.createIsName(null);
            fail("Expected NullPointerException for null field name");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
