package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

import sun.misc.Unsafe;

/**
 * Tests the {@link Injector#getName()} method.
 */
public class Injector_getName_5_SBTest {

    // Simple class used only to obtain a Field instance for testing.
    private static class Dummy {
        public int myTestField;
    }

    @Test
    public void testGetName() throws Exception {
        // Obtain the Field object we will inject.
        Field targetField = Dummy.class.getDeclaredField("myTestField");

        // -----------------------------------------------------------------
        // Create an Injector instance.
        // Injector does not have a public no‑arg constructor, so we try to
        // invoke a private no‑arg constructor if it exists; otherwise we fall
        // back to Unsafe.allocateInstance which creates an instance without
        // invoking any constructor.
        // -----------------------------------------------------------------
        Injector injector;
        try {
            Constructor<Injector> ctor = Injector.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            injector = ctor.newInstance();
        } catch (NoSuchMethodException nsme) {
            // No no‑arg constructor – use Unsafe to allocate the object.
            Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
            unsafeField.setAccessible(true);
            Unsafe unsafe = (Unsafe) unsafeField.get(null);
            injector = (Injector) unsafe.allocateInstance(Injector.class);
        }

        // Inject the Field into the Injector instance by setting the private
        // 'field' member via reflection.
        Field injectorField = Injector.class.getDeclaredField("field");
        injectorField.setAccessible(true);
        injectorField.set(injector, targetField);

        // Verify that getName() returns the exact name of the underlying field.
        String name = injector.getName();
        assertEquals("myTestField", name);
    }
}
