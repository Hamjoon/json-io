package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;

/**
 * Tests the {@link Accessor#getMethodHandle()} method.
 */
public class Accessor_getMethodHandle_4_SBTest {

    // Simple class used to obtain a Method for the Accessor.
    public static class Sample {
        public String greet(String name) {
            return "Hello " + name;
        }
    }

    @Test
    public void testGetMethodHandle() throws Throwable {
        // Obtain the Method object for Sample#greet(String)
        Method method = Sample.class.getMethod("greet", String.class);
        assertNotNull("Method should be found", method);

        // Build a MethodHandle for the method
        MethodHandle mh = MethodHandles.lookup().unreflect(method);
        assertNotNull("MethodHandle should be created", mh);

        // Create an Accessor wrapping the method.
        // The Accessor constructor expects:
        //   Field field,
        //   MethodHandle handle,
        //   String name,
        //   String type,
        //   boolean isGetter,
        //   boolean isSetter
        // For a regular method we pass null for the field and set the remaining
        // arguments to sensible defaults.
        Accessor accessor = new Accessor(
                null,                     // no Field
                mh,                       // the MethodHandle we just created
                method.getName(),         // method name
                method.getReturnType().getName(), // return type name
                false,                    // not a getter
                false                     // not a setter
        );
        assertNotNull("Accessor should be created", accessor);

        // Retrieve the MethodHandle from the Accessor
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull("MethodHandle should not be null", handle);

        // Invoke the handle and verify the result
        Sample instance = new Sample();
        Object result = handle.invoke(instance, "World");
        assertEquals("Hello World", result);
    }
}
