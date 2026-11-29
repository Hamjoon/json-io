package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link Injector#getUniqueFieldName()}.
 */
public class Injector_getUniqueFieldName_8_SBTest {

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Create an Injector instance via reflection (covers the case where no public ctor exists)
        Constructor<Injector> ctor = Injector.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Injector injector = ctor.newInstance();

        // Initially the unique field name should be null
        assertNull("uniqueFieldName should be null before it is set", injector.getUniqueFieldName());

        // Set the private field 'uniqueFieldName' to a known value
        Field uniqueField = Injector.class.getDeclaredField("uniqueFieldName");
        uniqueField.setAccessible(true);
        String expectedName = "myUniqueField_123";
        uniqueField.set(injector, expectedName);

        // Verify that getUniqueFieldName returns the value we injected
        assertEquals("getUniqueFieldName should return the value set via reflection",
                     expectedName, injector.getUniqueFieldName());
    }
}
