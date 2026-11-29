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
public class Accessor_getFieldOrMethodName_11_SBDTest {

    // Simple class used to obtain a field and a method for the test.
    private static class Sample {
        public int myField;
        public void myMethod() { /* no‑op */ }
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // ----- Test with a field -----
        Field field = Sample.class.getDeclaredField("myField");
        // The Accessor constructor requires many arguments; we only need to supply the
        // field and reasonable defaults for the remaining parameters.
        Accessor fieldAccessor = new Accessor(
                field,                     // the field itself
                null,                      // no MethodHandle
                null,                      // name (not needed for a field)
                null,                      // type (not needed for a field)
                false,                     // isMethod = false
                false);                    // isStatic = false (irrelevant for a field)
        assertEquals("myField", fieldAccessor.getFieldOrMethodName());

        // ----- Test with a method -----
        Method method = Sample.class.getDeclaredMethod("myMethod");
        // Obtain a MethodHandle for the method so we can pass it to the Accessor constructor.
        MethodHandle mh = MethodHandles.lookup().unreflect(method);
        Accessor methodAccessor = new Accessor(
                null,                      // no Field
                mh,                        // the MethodHandle for the method
                method.getName(),          // the method name
                null,                      // type (not needed for this test)
                true,                      // isMethod = true
                false);                    // isStatic = false (myMethod is an instance method)
        assertEquals("myMethod", methodAccessor.getFieldOrMethodName());
    }
}
