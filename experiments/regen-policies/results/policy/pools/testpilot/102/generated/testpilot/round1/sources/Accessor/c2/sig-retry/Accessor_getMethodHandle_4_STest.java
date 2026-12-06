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

        // Create a MethodHandle for the method
        MethodHandle mh = MethodHandles.lookup().unreflect(method);

        // Build the Accessor using the constructor that matches the library's signature
        // (Field field, MethodHandle handle, String name, String className,
        //  boolean isGetter, boolean isSetter)
        Accessor accessor = new Accessor(
                null,                     // no backing field for a method accessor
                mh,                       // the MethodHandle we just created
                method.getName(),         // method name
                method.getDeclaringClass().getName(), // declaring class name
                false,                    // not a getter
                false                     // not a setter
        );

        // Act – retrieve the MethodHandle from the Accessor
        MethodHandle handle = accessor.getMethodHandle();

        // Assert – the handle is not null and works as expected
        assertNotNull("MethodHandle should not be null", handle);

        Sample instance = new Sample();
        String result = (String) handle.invoke(instance, "World");

        assertEquals("Hello World", result);
    }
}
