package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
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

        // Create an Accessor instance via reflection (the constructor may be package‑private)
        Accessor accessor = (Accessor) Accessor.class.getDeclaredConstructor().newInstance();

        // Inject the MethodHandle into the private field 'methodHandle'
        Field mhField = Accessor.class.getDeclaredField("methodHandle");
        mhField.setAccessible(true);
        mhField.set(accessor, expectedHandle);

        // Act – retrieve the handle via the public getter
        MethodHandle actualHandle = accessor.getMethodHandle();

        // Assert – the getter returns the same handle that was injected
        assertSame("The MethodHandle returned by getMethodHandle() should be the same instance that was set",
                expectedHandle, actualHandle);

        // Additionally verify that a freshly created Accessor (with no handle set) returns null
        Accessor emptyAccessor = (Accessor) Accessor.class.getDeclaredConstructor().newInstance();
        assertNull("A newly constructed Accessor without a MethodHandle should return null",
                emptyAccessor.getMethodHandle());
    }
}
