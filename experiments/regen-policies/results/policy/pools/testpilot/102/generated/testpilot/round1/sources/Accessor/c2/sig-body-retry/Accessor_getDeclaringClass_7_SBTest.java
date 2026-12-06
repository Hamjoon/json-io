package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#getDeclaringClass()}.
 */
public class Accessor_getDeclaringClass_7_SBTest {

    @Test
    public void testGetDeclaringClass() throws Exception {
        // Arrange: a simple class with a field we can reflect on
        class Sample {
            public int myField;
        }

        // Obtain the Field instance for Sample.myField
        Field field = Sample.class.getDeclaredField("myField");

        // Create the Accessor that wraps the field.
        // The Accessor constructor requires several arguments; for a simple field accessor
        // we can pass null for the MethodHandle and reasonable defaults for the remaining
        // parameters (name, type name, and the boolean flags).
        Accessor accessor = new Accessor(
                field,                                 // the reflected field
                (MethodHandle) null,                   // no MethodHandle needed for a field
                field.getName(),                       // the field name
                field.getType().getName(),             // the field type name
                false,                                 // not a getter method
                false                                  // not a setter method
        );

        // Act: retrieve the declaring class via the Accessor
        Class<?> declaringClass = accessor.getDeclaringClass();

        // Assert: the declaring class should be Sample.class
        assertEquals("Accessor should return the class that declares the field",
                     Sample.class, declaringClass);
    }
}
