package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class Accessor_getMethodHandle_4_SBDTest {

    @Test
    public void testGetMethodHandle() throws Exception {
        // Obtain a MethodHandle for a dummy method defined in this test class
        Method dummy = Accessor_getMethodHandle_4_SBDTest.class.getDeclaredMethod("dummyMethod");
        dummy.setAccessible(true);
        MethodHandle expectedHandle = MethodHandles.lookup().unreflect(dummy);

        // Create an Accessor instance via reflection (using a no‑arg constructor if present)
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Accessor accessor = ctor.newInstance();

        // Inject the MethodHandle into the private field 'methodHandle'
        Field mhField = Accessor.class.getDeclaredField("methodHandle");
        mhField.setAccessible(true);
        mhField.set(accessor, expectedHandle);

        // Verify that getMethodHandle returns the injected handle
        assertSame("Accessor should return the injected MethodHandle", expectedHandle, accessor.getMethodHandle());

        // Set the field to null and verify that getMethodHandle returns null
        mhField.set(accessor, null);
        assertNull("Accessor should return null when no MethodHandle is set", accessor.getMethodHandle());
    }

    // Dummy method used only to obtain a MethodHandle for testing
    private static void dummyMethod() {
        // no‑op
    }
}
