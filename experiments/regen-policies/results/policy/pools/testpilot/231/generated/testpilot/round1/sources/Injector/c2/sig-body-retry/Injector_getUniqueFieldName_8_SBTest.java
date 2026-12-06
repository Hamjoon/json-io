package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@link Injector#getUniqueFieldName()} method.
 */
public class Injector_getUniqueFieldName_8_SBTest {

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Arrange: obtain a Field instance that can be used to invoke one of Injector's constructors.
        // The private field 'uniqueFieldName' exists in Injector, so we reuse it.
        Field uniqueField = Injector.class.getDeclaredField("uniqueFieldName");
        uniqueField.setAccessible(true);

        // Choose the constructor that takes (Field, String, String, boolean).
        Constructor<Injector> ctor = Injector.class.getDeclaredConstructor(
                Field.class, String.class, String.class, boolean.class);
        ctor.setAccessible(true);

        // Create an Injector instance using dummy values for the other parameters.
        Injector injector = ctor.newInstance(uniqueField, "dummy1", "dummy2", false);

        // Use reflection to set the private field 'uniqueFieldName' to a known value.
        String expectedName = "myUniqueField_123";
        uniqueField.set(injector, expectedName);

        // Act: retrieve the value via the public getter.
        String actualName = injector.getUniqueFieldName();

        // Assert: the getter should return the exact value we injected.
        assertEquals("The unique field name returned by getUniqueFieldName() does not match the expected value.",
                     expectedName, actualName);
    }
}
