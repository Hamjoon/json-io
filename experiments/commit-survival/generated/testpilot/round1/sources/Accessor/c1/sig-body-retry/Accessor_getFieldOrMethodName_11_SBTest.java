package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link Accessor#getFieldOrMethodName()} method.
 */
public class Accessor_getFieldOrMethodName_11_SBTest {

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // Sample class with a field and a method to be reflected upon
        class Sample {
            public int myField;
            public void myMethod() {}
        }

        // ---------- Field ----------
        Field field = Sample.class.getDeclaredField("myField");
        // The Accessor constructor expects: Field, MethodHandle, String, String, boolean, boolean
        // For a field we do not have a MethodHandle, so we pass null.
        // The two String arguments are the field name and the declaring class name.
        // The booleans are placeholder flags (e.g., isStatic, isAccessible) – false works for this test.
        Accessor fieldAccessor = new Accessor(
                field,
                null,
                field.getName(),
                field.getDeclaringClass().getName(),
                false,
                false
        );
        assertEquals("myField", fieldAccessor.getFieldOrMethodName());

        // ---------- Method ----------
        Method method = Sample.class.getDeclaredMethod("myMethod");
        // Obtain a MethodHandle for the method (required by the constructor)
        MethodHandle mh = MethodHandles.lookup().unreflect(method);
        Accessor methodAccessor = new Accessor(
                null,                     // no Field for a method accessor
                mh,
                method.getName(),
                method.getDeclaringClass().getName(),
                false,
                false
        );
        assertEquals("myMethod", methodAccessor.getFieldOrMethodName());
    }
}
