package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Injector_getUniqueFieldName_8_SBTest {

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Create an instance of Injector (uses the no‑arg constructor if present)
        Injector injector = new Injector();

        // Use reflection to set the private field 'uniqueFieldName' to a known value
        Field uniqueField = Injector.class.getDeclaredField("uniqueFieldName");
        uniqueField.setAccessible(true);
        String expected = "myUniqueFieldName";
        uniqueField.set(injector, expected);

        // Verify that getUniqueFieldName() returns the value we set
        assertEquals("The unique field name should match the value set via reflection",
                     expected, injector.getUniqueFieldName());
    }
}
