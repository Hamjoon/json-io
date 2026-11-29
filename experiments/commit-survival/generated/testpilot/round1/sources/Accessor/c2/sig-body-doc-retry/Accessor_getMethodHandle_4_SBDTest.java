package com.cedarsoftware.io.reflect;

import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Accessor_getMethodHandle_4_SBDTest {

    @Test
    public void testGetMethodHandle() throws Exception {
        // Arrange – create a MethodHandle for a known method (String.length())
        Method lengthMethod = String.class.getMethod("length");
        MethodHandle expectedHandle = MethodHandles.lookup().unreflect(lengthMethod);

        // Accessor does not have a public no‑arg constructor.
        // It has a package‑private constructor that takes (Method, boolean isGetter).
        // Use reflection to invoke that constructor.
        Accessor accessor = (Accessor) Accessor.class
                .getDeclaredConstructor(Method.class, boolean.class)
                .newInstance(lengthMethod, false);

        // Inject the MethodHandle into the private field 'methodHandle'
        Field mhField = Accessor.class.getDeclaredField("methodHandle");
        mhField.setAccessible(true);
        mhField.set(accessor, expectedHandle);

        // Act – retrieve the handle via the public getter
        MethodHandle actualHandle = accessor.getMethodHandle();

        // Assert – the getter returns the same handle that was injected
        assertSame(
                "The MethodHandle returned by getMethodHandle() should be the same instance that was set",
                expectedHandle,
                actualHandle
        );

        // Additionally verify that a freshly created Accessor (with no handle set) returns null
        Accessor emptyAccessor = (Accessor) Accessor.class
                .getDeclaredConstructor(Method.class, boolean.class)
                .newInstance(lengthMethod, false); // methodHandle not set, stays null
        assertNull(
                "A newly constructed Accessor without a MethodHandle should return null",
                emptyAccessor.getMethodHandle()
        );
    }
}
