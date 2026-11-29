package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Accessor#getFieldOrMethodName()}.
 */
public class Accessor_getFieldOrMethodName_11_SBDTest {

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // A simple class with a field and a method to be used for reflection.
        class Sample {
            public int myField;
            public void myMethod() { }
        }

        // Obtain the reflective objects.
        Field field = Sample.class.getDeclaredField("myField");
        Method method = Sample.class.getDeclaredMethod("myMethod");

        // Build the MethodHandle for the method (required by the Accessor constructor).
        MethodHandle mh = MethodHandles.lookup().unreflect(method);

        // Create Accessor instances using the public constructor that matches the library's API.
        // For a field accessor we pass the field, a null MethodHandle, the field name,
        // a null type string, and false for both getter/setter flags (they are irrelevant for this test).
        Accessor fieldAccessor = new Accessor(field, null, field.getName(), null, false, false);

        // For a method accessor we pass a null Field, the MethodHandle, the method name,
        // the method's return type name (or any string – not used by getFieldOrMethodName),
        // and false for both getter/setter flags.
        Accessor methodAccessor = new Accessor(null, mh, method.getName(),
                method.getReturnType().getName(), false, false);

        // ----- Act -----------------------------------------------------------
        String fieldName = fieldAccessor.getFieldOrMethodName();
        String methodName = methodAccessor.getFieldOrMethodName();

        // ----- Assert --------------------------------------------------------
        assertEquals("myField", fieldName);
        assertEquals("myMethod", methodName);
    }
}
