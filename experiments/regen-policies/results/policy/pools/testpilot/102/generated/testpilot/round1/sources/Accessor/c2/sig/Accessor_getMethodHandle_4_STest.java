package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getMethodHandle()}.
 */
public class Accessor_getMethodHandle_4_STest {

    @Test
    public void testGetMethodHandle() throws Throwable {
        // Arrange – a simple class with a method we can reflect on
        class Sample {
            public String greet(String name) {
                return "Hello " + name;
            }
        }

        // Obtain the Method object for Sample#greet
        Method method = Sample.class.getMethod("greet", String.class);

        // Create the Accessor that wraps the Method
        Accessor accessor = new Accessor(method);

        // Act – retrieve the MethodHandle
        MethodHandle handle = accessor.getMethodHandle();

        // Assert – the handle is not null and works as expected
        assertNotNull("MethodHandle should not be null", handle);

        Sample instance = new Sample();
        String result = (String) handle.invoke(instance, "World");

        assertEquals("Hello World", result);
    }
}
