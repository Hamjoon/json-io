package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getFieldOrMethodName()}.
 */
public class Accessor_getFieldOrMethodName_11_SDTest {

    // Simple class used to obtain a field and a method for the test.
    private static class Sample {
        private int value;

        public int getValue() {
            return value;
        }
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // Obtain a MethodHandles.Lookup instance.
        MethodHandles.Lookup lookup = MethodHandles.lookup();

        // ---------- Test with a field ----------
        Field field = Sample.class.getDeclaredField("value");
        // Create a MethodHandle for the field getter.
        MethodHandle fieldGetterHandle = lookup.unreflectGetter(field);

        // Accessor has a (package‑private) constructor (MethodHandle, String).
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(MethodHandle.class, String.class);
        ctor.setAccessible(true);
        Accessor fieldAccessor = ctor.newInstance(fieldGetterHandle, field.getName());

        // Verify that the accessor reports the field name.
        assertEquals("value", fieldAccessor.getFieldOrMethodName());

        // ---------- Test with a method ----------
        Method method = Sample.class.getDeclaredMethod("getValue");
        // Create a MethodHandle for the method.
        MethodHandle methodHandle = lookup.unreflect(method);
        Accessor methodAccessor = ctor.newInstance(methodHandle, method.getName());

        // Verify that the accessor reports the method name.
        assertEquals("getValue", methodAccessor.getFieldOrMethodName());
    }
}
