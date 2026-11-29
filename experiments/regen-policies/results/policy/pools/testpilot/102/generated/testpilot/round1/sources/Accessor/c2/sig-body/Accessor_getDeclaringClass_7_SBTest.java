package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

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

        // Create the Accessor that wraps the field
        Accessor accessor = new Accessor(field);

        // Act: retrieve the declaring class via the Accessor
        Class<?> declaringClass = accessor.getDeclaringClass();

        // Assert: the declaring class should be Sample.class
        assertEquals("Accessor should return the class that declares the field",
                     Sample.class, declaringClass);
    }
}
