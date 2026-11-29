package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link Injector#getName()} method.
 */
public class Injector_getName_5_SBTest {

    @Test
    public void testGetName() throws Exception {
        // Arrange: create a dummy class with a known field name
        class Dummy {
            public int myTestField;
        }

        // Obtain the reflective Field instance for the dummy field
        Field field = Dummy.class.getDeclaredField("myTestField");

        // Act: construct an Injector using the constructor that accepts
        // (Field, Object, String, String). The extra arguments are not needed
        // for this test, so we pass null for them.
        Injector injector = new Injector(field, null, null, null);

        // Assert: getName() should return the exact name of the underlying field
        assertEquals("myTestField", injector.getName());
    }
}
