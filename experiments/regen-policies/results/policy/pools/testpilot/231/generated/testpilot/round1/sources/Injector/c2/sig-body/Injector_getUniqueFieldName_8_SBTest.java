package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link Injector#getUniqueFieldName()} method.
 */
public class Injector_getUniqueFieldName_8_SBTest {

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Arrange: create an Injector instance (using the no‑arg constructor)
        Injector injector = new Injector();

        // Use reflection to set the private field 'uniqueFieldName' to a known value.
        Field uniqueField = Injector.class.getDeclaredField("uniqueFieldName");
        uniqueField.setAccessible(true);
        String expectedName = "myUniqueField_123";
        uniqueField.set(injector, expectedName);

        // Act: retrieve the value via the public getter.
        String actualName = injector.getUniqueFieldName();

        // Assert: the getter should return the exact value we injected.
        assertEquals("The unique field name returned by getUniqueFieldName() does not match the expected value.",
                     expectedName, actualName);
    }
}
