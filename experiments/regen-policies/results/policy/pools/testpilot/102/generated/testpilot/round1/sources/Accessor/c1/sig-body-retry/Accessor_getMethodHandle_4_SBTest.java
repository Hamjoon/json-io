package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the {@link Accessor#getMethodHandle()} method.
 */
public class Accessor_getMethodHandle_4_SBTest {

    // Simple class used to obtain a MethodHandle for testing.
    public static class Dummy {
        public String greet(String name) {
            return "Hello " + name;
        }
    }

    @Test
    public void testGetMethodHandle() throws Exception {
        // Obtain the reflective Method for Dummy#greet
        Method method = Dummy.class.getMethod("greet", String.class);

        // Create a MethodHandle directly from the Method
        MethodHandle expectedHandle = MethodHandles.lookup().unreflect(method);

        // -----------------------------------------------------------------
        // Construct an Accessor instance.
        // The public constructor of Accessor expects:
        //   (Field field,
        //    MethodHandle methodHandle,
        //    String name,
        //    String type,
        //    boolean getter,
        //    boolean setter)
        // For a method accessor we can pass `null` for the field and
        // reasonable dummy values for the remaining arguments.
        // -----------------------------------------------------------------
        java.lang.reflect.Constructor<Accessor> ctor =
                Accessor.class.getDeclaredConstructor(Field.class,
                                                      MethodHandle.class,
                                                      String.class,
                                                      String.class,
                                                      boolean.class,
                                                      boolean.class);
        ctor.setAccessible(true);
        Accessor accessor = ctor.newInstance(null,
                                            expectedHandle,
                                            method.getName(),
                                            method.getReturnType().getName(),
                                            true,   // treat as a getter
                                            false); // not a setter

        // Verify that the handle returned by the accessor is the same as the one we built.
        MethodHandle actualHandle = accessor.getMethodHandle();

        // MethodHandle implements equals based on the underlying method and type,
        // so an equality check is sufficient.
        assertThat(actualHandle, Matchers.equalTo(expectedHandle));

        // Additionally, ensure the handle works as expected.
        Dummy dummy = new Dummy();
        String result = (String) actualHandle.invoke(dummy, "World");
        assertEquals("Hello World", result);
    }
}
