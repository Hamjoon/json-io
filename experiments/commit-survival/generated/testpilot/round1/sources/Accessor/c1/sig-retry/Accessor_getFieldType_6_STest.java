package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Accessor#getFieldType()}.
 */
public class Accessor_getFieldType_6_STest {

    // Simple class used for reflection in the test
    private static class Sample {
        public int intField;
        private String strField;

        public String getStrField() {
            return strField;
        }
    }

    @Test
    public void testGetFieldType() throws Exception {
        // ----- Test with a Field accessor -----
        Field intField = Sample.class.getDeclaredField("intField");
        // The Accessor constructor requires a MethodHandle and a few meta‑data arguments.
        // For a pure field accessor we can pass null for the MethodHandle and sensible defaults
        // for the remaining parameters.
        Accessor fieldAccessor = new Accessor(
                intField,                     // the reflected field
                null,                         // no MethodHandle for a field
                intField.getName(),           // logical name
                intField.getType().getName(), // type name
                false,                        // isGetter flag
                false                         // isSetter flag
        );
        assertEquals("Field accessor should report the field's type",
                int.class, fieldAccessor.getFieldType());

        // ----- Test with a Method accessor (getter) -----
        Method getter = Sample.class.getDeclaredMethod("getStrField");
        // Obtain a MethodHandle for the getter method.
        MethodHandle getterHandle = MethodHandles.lookup().unreflect(getter);
        Accessor methodAccessor = new Accessor(
                null,                                 // no Field for a method accessor
                getterHandle,                         // MethodHandle for the getter
                getter.getName(),                     // logical name
                getter.getReturnType().getName(),     // return type name
                true,                                 // isGetter flag
                false                                 // isSetter flag
        );
        assertEquals("Method accessor should report the method's return type",
                String.class, methodAccessor.getFieldType());
    }
}
