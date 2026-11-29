package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_SBDTest {

    @Test
    public void testCreateIsName() {
        // Typical field names
        assertEquals("isName", IsMethodAccessorFactory.createIsName("name"));
        assertEquals("isX", IsMethodAccessorFactory.createIsName("x"));
        assertEquals("isURL", IsMethodAccessorFactory.createIsName("uRL"));
        assertEquals("isAfield", IsMethodAccessorFactory.createIsName("afield"));
        assertEquals("isAfield", IsMethodAccessorFactory.createIsName("Afield")); // first char already uppercase

        // Null argument should throw NullPointerException
        try {
            IsMethodAccessorFactory.createIsName(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected behavior
        }

        // Empty string should throw StringIndexOutOfBoundsException
        try {
            IsMethodAccessorFactory.createIsName("");
            fail("Expected StringIndexOutOfBoundsException for empty string");
        } catch (StringIndexOutOfBoundsException expected) {
            // expected behavior
        }
    }
}
