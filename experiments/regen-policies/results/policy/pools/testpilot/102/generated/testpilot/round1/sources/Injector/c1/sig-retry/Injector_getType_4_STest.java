package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Tests for {@link Injector#getType()}.
 *
 * The {@code Injector} class does not expose a public constructor that directly accepts a {@link Field}
 * or a {@link Method}.  Instead it provides package‑private constructors that are used internally by the
 * library.  To be able to test the behaviour we obtain those constructors via reflection and invoke them
 * with the minimal set of arguments required for the test scenario.
 */
public class Injector_getType_4_STest {

    // Simple class used for reflection in the test
    public static class Sample {
        private String value;
        public void setNumber(int number) { /* no‑op */ }
    }

    /**
     * Creates an {@link Injector} that represents a field injection.
     *
     * @param field the field to be injected
     * @return an {@code Injector} instance configured for the given field
     */
    private static Injector createFieldInjector(Field field) throws Exception {
        // The constructor used by the library for field injection is:
        //   Injector(Field field, String name, String something, boolean something)
        // The two {@code String} arguments are not used by {@code getType()}, so we can pass {@code null}.
        // The {@code boolean} flag is also irrelevant for the type‑resolution logic.
        Constructor<Injector> ctor = Injector.class.getDeclaredConstructor(Field.class, String.class, String.class, boolean.class);
        ctor.setAccessible(true);
        return ctor.newInstance(field, null, null, false);
    }

    /**
     * Creates an {@link Injector} that represents a method (setter) injection.
     *
     * @param method the method to be injected
     * @return an {@code Injector} instance configured for the given method
     */
    private static Injector createMethodInjector(Method method) throws Exception {
        // The constructor used by the library for method injection is:
        //   Injector(Field dummyField, MethodHandle mh, String name, String something)
        // The first {@code Field} argument is unused for method injection, so we pass {@code null}.
        // The two {@code String} arguments are not required for {@code getType()}, so we pass {@code null}.
        MethodHandle mh = MethodHandles.lookup().unreflect(method);
        Constructor<Injector> ctor = Injector.class.getDeclaredConstructor(Field.class, java.lang.invoke.MethodHandle.class, String.class, String.class);
        ctor.setAccessible(true);
        return ctor.newInstance(null, mh, null, null);
    }

    @Test
    public void testGetType() throws Exception {
        // ----- Test field injection -----
        Field field = Sample.class.getDeclaredField("value");
        Injector fieldInjector = createFieldInjector(field);
        // The type of the field should be String.class
        assertEquals("Injector should return the field's type", String.class, fieldInjector.getType());

        // ----- Test method injection (setter) -----
        Method method = Sample.class.getDeclaredMethod("setNumber", int.class);
        Injector methodInjector = createMethodInjector(method);
        // For a setter method the injectable type is the type of its first parameter (int)
        assertEquals("Injector should return the method's first parameter type", int.class, methodInjector.getType());

        // ----- Verify that an unexpected member throws JsonIoException -----
        // Create an Injector with a method that has no parameters (e.g., toString)
        Method noArgMethod = Sample.class.getDeclaredMethod("toString");
        Injector badInjector = createMethodInjector(noArgMethod);
        try {
            // getType() is expected to fail because the method has no parameters
            badInjector.getType();
            fail("Expected JsonIoException for method with no parameters");
        } catch (JsonIoException e) {
            // Expected path – the exception message should mention the inability to determine a type
            assertTrue("Exception message should mention 'parameter'", e.getMessage().contains("parameter"));
        }
    }
}
