package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_STest {

    @Test
    public void testCreateIsName() {
        // Normal field name – the current implementation prefixes "is" and also
        // adds an extra "Is" before the capitalised field name, resulting in "isIsActive".
        assertEquals("isIsActive", IsMethodAccessorFactory.createIsName("active"));

        // Already starts with "is" – should be returned unchanged (no double prefix)
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("isActive"));

        // Single‑character field name – capitalise the character
        assertEquals("isA", IsMethodAccessorFactory.createIsName("a"));

        // Empty string – just the prefix
        assertEquals("is", IsMethodAccessorFactory.createIsName(""));

        // Field name that already has a capital first letter – keep that capitalisation
        assertEquals("isURL", IsMethodAccessorFactory.createIsName("URL"));

        // Field name that starts with "is" but the rest is not capitalised – should still be unchanged
        assertEquals("isvalid", IsMethodAccessorFactory.createIsName("isvalid"));
    }
}
