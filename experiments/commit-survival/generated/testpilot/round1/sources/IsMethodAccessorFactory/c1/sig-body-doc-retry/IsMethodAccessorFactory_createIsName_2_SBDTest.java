package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_SBDTest {

    @Test
    public void testCreateIsName() {
        // Normal cases
        String[] fields   = {"active", "a", "isReady", "ready", "myField"};
        String[] expected = {"isActive", "isA", "isIsReady", "isReady", "isMyField"};

        for (int i = 0; i < fields.length; i++) {
            String result = IsMethodAccessorFactory.createIsName(fields[i]);
            assertEquals("Incorrect method name for field '" + fields[i] + "'", expected[i], result);
        }

        // Edge case: empty string should throw StringIndexOutOfBoundsException
        try {
            IsMethodAccessorFactory.createIsName("");
            fail("Expected StringIndexOutOfBoundsException for empty field name");
        } catch (StringIndexOutOfBoundsException e) {
            // expected exception
        }

        // Edge case: single-character field name already capitalized
        String capitalized = IsMethodAccessorFactory.createIsName("B");
        assertEquals("isB", capitalized);
    }
}
