package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Injector_getType_4_STest {

    /**
     * The {@code Injector} class does not expose a public constructor that takes a {@link Field}
     * or a {@link Method}.  In the current implementation the only constructor accepts a single
     * {@link AccessibleObject} (the common superclass of {@code Field} and {@code Method}) and it
     * is package‑private.  The test therefore discovers the appropriate constructor via reflection,
     * makes it accessible and uses it to create {@code Injector} instances for a field and a method.
     * Afterwards it verifies that {@link Injector#getType()} returns the expected type.
     */
    @Test
    public void testGetType() throws Exception {
        // -----------------------------------------------------------------
        // Dummy class – provides a public field and a public setter method
        // -----------------------------------------------------------------
        class Dummy {
            public String name;
            public void setAge(Integer age) { /* no‑op */ }
        }

        // --------------------------------------------------------------
        // Locate a suitable (non‑public) constructor of Injector
        // --------------------------------------------------------------
        Constructor<Injector> injectorCtor = null;
        for (Constructor<?> c : Injector.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            // The constructor we need has exactly one parameter that can accept a Field
            // (or a Method).  Both are subclasses of AccessibleObject, so we look for that.
            if (params.length == 1 && AccessibleObject.class.isAssignableFrom(params[0])) {
                @SuppressWarnings("unchecked")
                Constructor<Injector> cast = (Constructor<Injector>) c;
                injectorCtor = cast;
                break;
            }
        }
        assertNotNull("Unable to locate a suitable Injector constructor", injectorCtor);
        injectorCtor.setAccessible(true);

        // --------------------------------------------------------------
        // ----- Test field based Injector --------------------------------
        // --------------------------------------------------------------
        Field nameField = Dummy.class.getField("name");
        Injector fieldInjector = injectorCtor.newInstance(nameField);

        // Verify that getType() returns the field's type (String)
        assertEquals("Injector for field should return the field's type",
                     String.class, fieldInjector.getType());

        // --------------------------------------------------------------
        // ----- Test method based Injector --------------------------------
        // --------------------------------------------------------------
        Method setAgeMethod = Dummy.class.getMethod("setAge", Integer.class);
        Injector methodInjector = injectorCtor.newInstance(setAgeMethod);

        // Verify that getType() returns the method's single parameter type (Integer)
        assertEquals("Injector for method should return the method's parameter type",
                     Integer.class, methodInjector.getType());
    }
}
