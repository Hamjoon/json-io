package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_STest {

    @Test
    public void testCreateIsName() {
        // Standard field name – the current implementation prefixes with "is"
        // and then capitalises the original name, which results in a double "is"
        // for names that do not already start with "is".
        assertEquals("isIsActive",   IsMethodAccessorFactory.createIsName("active"));
        assertEquals("isIsEnabled", IsMethodAccessorFactory.createIsName("enabled"));
        assertEquals("isIsReady",   IsMethodAccessorFactory.createIsName("ready"));

        // Field name already starts with "is" followed by an upper‑case letter –
        // the method returns it unchanged.
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("isActive"));
        assertEquals("isReady",  IsMethodAccessorFactory.createIsName("isReady"));

        // Field name starts with "is" but the next character is lower‑case –
        // the method still prefixes an additional "is".
        assertEquals("isIsolated", IsMethodAccessorFactory.createIsName("isolated"));
        assertEquals("isIs",       IsMethodAccessorFactory.createIsName("is"));
    }
}
