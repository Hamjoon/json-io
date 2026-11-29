package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_createIsName_2_STest {

    @Test
    public void testCreateIsName() {
        // Typical lower‑case field name
        String result1 = IsMethodAccessorFactory.createIsName("active");
        assertEquals("isActive", result1);

        // Field name already starts with a capital letter
        String result2 = IsMethodAccessorFactory.createIsName("Enabled");
        assertEquals("isEnabled", result2);

        // Single‑character field name
        String result3 = IsMethodAccessorFactory.createIsName("x");
        assertEquals("isX", result3);

        // Field name that already begins with "is"
        String result4 = IsMethodAccessorFactory.createIsName("isReady");
        // The factory does not try to be clever – it simply prefixes "is" and capitalises the first character.
        assertEquals("isIsReady", result4);
    }
}
