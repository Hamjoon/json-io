package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

public class Accessor_getMethodHandle_4_SBTest {

    // a simple static method used to obtain a MethodHandle for testing
    private static String dummyMethod(String s) {
        return s;
    }

    @Test
    public void testGetMethodHandle() throws Exception {
        // Obtain a MethodHandle for the dummyMethod
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle expectedHandle = lookup.findStatic(
                Accessor_getMethodHandle_4_SBTest.class,
                "dummyMethod",
                MethodType.methodType(String.class, String.class));

        // Create an instance of Accessor via reflection (it has a no‑arg constructor)
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Accessor accessor = ctor.newInstance();

        // Inject the MethodHandle into the private field 'methodHandle'
        Field mhField = Accessor.class.getDeclaredField("methodHandle");
        mhField.setAccessible(true);
        mhField.set(accessor, expectedHandle);

        // Verify that getMethodHandle() returns the same handle we injected
        MethodHandle actualHandle = accessor.getMethodHandle();
        assertSame("The MethodHandle returned by getMethodHandle() should be the one set via reflection",
                expectedHandle, actualHandle);
    }
}
