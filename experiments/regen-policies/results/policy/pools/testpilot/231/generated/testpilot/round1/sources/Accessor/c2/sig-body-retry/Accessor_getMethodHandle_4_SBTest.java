package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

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

        // -----------------------------------------------------------------
        // Accessor does not have a public no‑arg constructor.  Instead we look
        // for a constructor that accepts a MethodHandle (the library provides
        // one such constructor).  If the constructor also expects a second
        // boolean argument (e.g. “isGetter”), we supply a default value.
        // -----------------------------------------------------------------
        Constructor<?>[] ctors = Accessor.class.getDeclaredConstructors();
        Constructor<?> target = null;
        for (Constructor<?> c : ctors) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 1 && p[0] == MethodHandle.class) {
                target = c;
                break;
            }
            if (p.length == 2 && p[0] == MethodHandle.class && p[1] == boolean.class) {
                target = c;
                break;
            }
        }
        assertNotNull("Unable to locate a suitable Accessor constructor", target);
        target.setAccessible(true);

        Accessor accessor;
        if (target.getParameterCount() == 1) {
            accessor = (Accessor) target.newInstance(expectedHandle);
        } else {
            // second parameter is a boolean – use false as a sensible default
            accessor = (Accessor) target.newInstance(expectedHandle, false);
        }

        // Verify that getMethodHandle() returns the same handle we supplied
        MethodHandle actualHandle = accessor.getMethodHandle();
        assertSame(
                "The MethodHandle returned by getMethodHandle() should be the one supplied to the constructor",
                expectedHandle,
                actualHandle);
    }
}
