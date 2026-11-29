package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Injector#getName()}.
 */
public class Injector_getName_5_SUTest {

    @Test
    public void testGetName() throws Exception {
        // Arrange: a simple class with a field whose name we know.
        class Sample {
            public String sampleField;
        }

        // Obtain the Field object for the declared field.
        Field field = Sample.class.getDeclaredField("sampleField");

        // Act: create an Injector for that field and retrieve its name.
        // The Injector constructor that matches the available signatures is:
        // Injector(Field field, String name, String type, boolean required)
        // We pass the field's actual name, a null type (not needed for this test),
        // and 'false' for the required flag.
        Injector injector = new Injector(field, field.getName(), null, false);
        String actualName = injector.getName();

        // Assert: the name reported by the injector matches the field name.
        assertEquals("sampleField", actualName);
    }
}
