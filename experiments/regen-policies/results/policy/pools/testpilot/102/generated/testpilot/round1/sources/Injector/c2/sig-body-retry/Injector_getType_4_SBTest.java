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

        // Find a *non‑public* constructor of Injector that can accept the field
        // (and optionally a target instance).  The Injector constructors are
        // package‑private, so we must use getDeclaredConstructors() and make them
        // accessible via reflection.
        Constructor<Injector> ctor = null;
        for (Constructor<?> c : Injector.class.getDeclaredConstructors()) {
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
        assertNotNull("No suitable Injector constructor found", ctor);

        // Make the constructor accessible (it is not public).
        ctor.setAccessible(true);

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
