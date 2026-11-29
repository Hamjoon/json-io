package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getMethodHandle()}.
 */
public class Accessor_getMethodHandle_4_STest {

    // Simple class used for reflection.
    private static class Sample {
        public String greet(String name) {
            return "Hello " + name;
        }
    }

    @Test
    public void testGetMethodHandle() throws Throwable {
        // Obtain the Method object for Sample#greet(String)
        Method method = Sample.class.getMethod("greet", String.class);

        // Convert the Method to a MethodHandle using a public lookup
        MethodHandle mh = MethodHandles.lookup().unreflect(method);

        // Create an Accessor for that method.
        // The Accessor constructor expects:
        //   Field field,
        //   MethodHandle methodHandle,
        //   String name,
        //   String className,
        //   boolean isGetter,
        //   boolean isSetter
        // For a regular method accessor we pass null for the field and false for the flags.
        Accessor accessor = new Accessor(
                null,               // no backing field
                mh,                 // the method handle we just created
                method.getName(),   // method name
                method.getDeclaringClass().getName(),
                false,              // not a getter
                false);             // not a setter

        // Retrieve the MethodHandle from the Accessor
        MethodHandle handle = accessor.getMethodHandle();

        // Verify that the handle is not null
        assertNotNull("MethodHandle should not be null", handle);

        // Invoke the handle and verify the result
        Sample instance = new Sample();
        Object result = handle.invoke(instance, "World");
        assertEquals("Hello World", result);
    }
}
