package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getFieldOrMethodName()}.
 */
public class Accessor_getFieldOrMethodName_11_SDTest {

    // Simple POJO used for reflection in the test
    private static class Sample {
        private String value;

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // ----- Test with a field -----
        Field field = Sample.class.getDeclaredField("value");
        // The Accessor constructor requires several arguments; for a field we pass the
        // field itself, a null MethodHandle, the field name, a null method name,
        // and false for both getter and setter flags.
        Accessor fieldAccessor = new Accessor(field, null, "value", null, false, false);
        assertEquals("value", fieldAccessor.getFieldOrMethodName());

        // ----- Test with a method -----
        Method method = Sample.class.getDeclaredMethod("getValue");
        // Obtain a MethodHandle for the method.
        MethodHandle methodHandle = MethodHandles.lookup().unreflect(method);
        // For a method accessor we pass a null Field, the MethodHandle, a null field name,
        // the method name, and indicate that this is a getter (true) and not a setter (false).
        Accessor methodAccessor = new Accessor(null, methodHandle, null, "getValue", true, false);
        assertEquals("getValue", methodAccessor.getFieldOrMethodName());
    }
}
