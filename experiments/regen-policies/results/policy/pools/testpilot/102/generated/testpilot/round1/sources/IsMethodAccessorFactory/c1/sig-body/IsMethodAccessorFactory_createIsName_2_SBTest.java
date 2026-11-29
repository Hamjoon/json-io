package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_SBTest {

    @Test
    public void testCreateIsName() {
        // Typical field names
        assertEquals("isName", IsMethodAccessorFactory.createIsName("name"));
        assertEquals("isX", IsMethodAccessorFactory.createIsName("x"));
        assertEquals("isURL", IsMethodAccessorFactory.createIsName("uRL"));
        assertEquals("isAfield", IsMethodAccessorFactory.createIsName("afield"));

        // Verify that an empty string causes the expected exception
        try {
            IsMethodAccessorFactory.createIsName("");
            fail("Expected StringIndexOutOfBoundsException for empty field name");
        } catch (StringIndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
