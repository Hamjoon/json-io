package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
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

        // Act: construct an Injector (the JsonIo library allows null for the
        // target object and JsonReader when they are not needed for this test)
        Injector injector = new Injector(field, null, null);

        // Assert: getName() should return the exact name of the underlying field
        assertEquals("myTestField", injector.getName());
    }
}
