package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link Injector#getName()} method.
 */
public class Injector_getName_5_SBUTest {

    // Simple class used only for obtaining a Field instance.
    private static class Sample {
        // The field name we will verify via Injector#getName()
        private String sampleField;
    }

    @Test
    public void testGetName() throws Exception {
        // Obtain the Field object for Sample.sampleField
        Field field = Sample.class.getDeclaredField("sampleField");

        // Injector does not expose a public constructor that takes a Field in all versions,
        // so we obtain the (possibly non‑public) constructor via reflection and make it accessible.
        Constructor<Injector> ctor = Injector.class.getDeclaredConstructor(Field.class);
        ctor.setAccessible(true);
        Injector injector = ctor.newInstance(field);

        // Verify that getName() simply returns the underlying field's name.
        assertEquals("sampleField", injector.getName());
    }
}
