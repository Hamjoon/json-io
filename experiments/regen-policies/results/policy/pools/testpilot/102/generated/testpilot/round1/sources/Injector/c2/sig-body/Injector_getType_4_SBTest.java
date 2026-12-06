package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@link Injector#getType()} method.
 */
public class Injector_getType_4_SBTest {

    @Test
    public void testGetType() throws Exception {
        // A simple class with fields of known types.
        class Sample {
            public String text;
            private int number;
        }

        Sample sample = new Sample();

        // Obtain a field whose type we know (String.class).
        Field field = Sample.class.getDeclaredField("text");

        // Find a public constructor of Injector that can accept the field (and optionally a target instance).
        Constructor<Injector> ctor = null;
        for (Constructor<?> c : Injector.class.getConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length == 1 && params[0] == Field.class) {
                // Constructor: Injector(Field)
                ctor = (Constructor<Injector>) c;
                break;
            }
            if (params.length == 2 && params[0] == Field.class) {
                // Constructor: Injector(Field, Object)
                ctor = (Constructor<Injector>) c;
                break;
            }
        }
        assertNotNull("No suitable public Injector constructor found", ctor);

        // Instantiate the Injector using the discovered constructor.
        Injector injector;
        if (ctor.getParameterCount() == 1) {
            injector = ctor.newInstance(field);
        } else {
            injector = ctor.newInstance(field, sample);
        }

        // Verify that getType() returns the exact type of the field.
        assertEquals("Injector#getType() should return the field's declared type",
                     String.class, injector.getType());
    }
}
