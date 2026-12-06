package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Fixed test for {@link Injector#getName()}.
 * <p>
 * The {@code Injector} class does not provide a public constructor that takes only a {@code Field}
 * or a {@code Method}.  Instead it offers constructors that accept a {@code Field} together with
 * additional parameters.  To create an {@code Injector} for a field we pass the {@code Field}
 * instance and {@code null} for the remaining arguments.  To create an {@code Injector} for a
 * method we pass {@code null} for the {@code Field} argument and supply the {@code Method}
 * instance as the second (generic {@code Object}) argument.  This matches the available
 * {@code Injector(Field, Object, String, String)} constructor and allows the test to compile
 * and run against the current implementation.
 */
public class Injector_getName_5_SUTest {

    @Test
    public void testGetName() throws Exception {
        // Sample class with a field and a method to be wrapped by Injector
        class Sample {
            public String myField;
            public void setMyField(String value) { }
        }

        // ---- Test with a Field -------------------------------------------------
        Field field = Sample.class.getDeclaredField("myField");
        // Use the constructor Injector(Field, Object, String, String)
        // The extra arguments are not needed for this test, so we pass null.
        Injector fieldInjector = new Injector(field, null, null, null);
        assertEquals("myField", fieldInjector.getName());

        // ---- Test with a Method ------------------------------------------------
        Method method = Sample.class.getDeclaredMethod("setMyField", String.class);
        // For a method we pass null as the Field argument and the Method as the generic Object argument.
        Injector methodInjector = new Injector(null, method, null, null);
        assertEquals("setMyField", methodInjector.getName());
    }
}
