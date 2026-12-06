package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_STest {

    @Test
    public void testCreateIsName_NullInputThrowsNPE() {
        try {
            IsMethodAccessorFactory.createIsName(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testCreateIsName_EmptyInputReturnsNull() {
        assertNull(IsMethodAccessorFactory.createIsName(""));
    }

    @Test
    public void testCreateIsName_RegularFieldNames() {
        // regular field name – first letter capitalised and prefixed with "is"
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"));
        assertEquals("isEnabled", IsMethodAccessorFactory.createIsName("enabled"));
        assertEquals("isX", IsMethodAccessorFactory.createIsName("x"));
    }

    @Test
    public void testCreateIsName_AlreadyIsPrefixWithUpperCase() {
        // field name already starts with "is" followed by an upper‑case letter – should be returned unchanged
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("isActive"));
        assertEquals("isReady", IsMethodAccessorFactory.createIsName("isReady"));
    }

    @Test
    public void testCreateIsName_IsPrefixWithoutUpperCase() {
        // field name starts with "is" but not followed by an upper‑case letter – treat as normal name
        assertEquals("isIsolated", IsMethodAccessorFactory.createIsName("isolated"));
        assertEquals("isIs", IsMethodAccessorFactory.createIsName("is"));
    }
}
