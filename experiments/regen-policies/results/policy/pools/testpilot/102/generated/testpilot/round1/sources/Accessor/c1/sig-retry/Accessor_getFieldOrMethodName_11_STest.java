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
public class Accessor_getFieldOrMethodName_11_STest {

    // Simple class used for reflection in the test
    private static class Sample {
        public int myField;

        public void myMethod() { }

        private String getSecret() { return "secret"; }
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // --- Field accessor -------------------------------------------------
        Field field = Sample.class.getDeclaredField("myField");
        // Accessor constructor: (Field, MethodHandle, String fieldName, String methodName,
        //                      boolean isGetter, boolean isSetter)
        Accessor fieldAccessor = new Accessor(field, null, field.getName(), null, false, false);
        assertEquals("myField", fieldAccessor.getFieldOrMethodName());

        // --- Method accessor (regular method) -------------------------------
        Method method = Sample.class.getDeclaredMethod("myMethod");
        MethodHandle methodHandle = MethodHandles.lookup().unreflect(method);
        Accessor methodAccessor = new Accessor(null, methodHandle, null, method.getName(), false, false);
        assertEquals("myMethod", methodAccessor.getFieldOrMethodName());

        // --- Method accessor (getter‑style method) -------------------------
        Method getter = Sample.class.getDeclaredMethod("getSecret");
        MethodHandle getterHandle = MethodHandles.lookup().unreflect(getter);
        Accessor getterAccessor = new Accessor(null, getterHandle, null, getter.getName(), false, false);
        assertEquals("getSecret", getterAccessor.getFieldOrMethodName());
    }
}
