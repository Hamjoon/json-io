package com.cedarsoftware.io.reflect;

import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Accessor_isMethod_5_SBTest {

    @Test
    public void testIsMethod() throws Exception {
        // Dummy class with a field and a method to reflect on
        class Dummy {
            public int field;
            public void method() { }
        }

        // -----------------------------------------------------------------
        // Create an Accessor for the method.
        // The Accessor constructor used by the library expects:
        //   (Field field, MethodHandle handle, String name,
        //    String type, boolean isGetter, boolean isSetter)
        // For a method we pass `null` for the Field argument and supply a
        // MethodHandle obtained via MethodHandles.lookup().
        // -----------------------------------------------------------------
        Method method = Dummy.class.getDeclaredMethod("method");
        MethodHandle methodHandle = MethodHandles.lookup().unreflect(method);
        Accessor methodAccessor = new Accessor(
                null,                                 // no Field
                methodHandle,                         // handle for the method
                method.getName(),                     // name of the member
                method.getReturnType().getName(),     // return type (void -> "void")
                false,                                // not a getter
                false                                 // not a setter
        );
        assertTrue("Accessor created from a Method should report isMethod() == true",
                methodAccessor.isMethod());

        // -----------------------------------------------------------------
        // Create an Accessor for the field.
        // For a field we provide the Field instance and a null MethodHandle.
        // -----------------------------------------------------------------
        Field field = Dummy.class.getDeclaredField("field");
        Accessor fieldAccessor = new Accessor(
                field,                                 // the Field instance
                null,                                  // no MethodHandle
                field.getName(),                       // name of the field
                field.getType().getName(),             // field type
                false,                                 // not a getter (irrelevant here)
                false                                  // not a setter (irrelevant here)
        );
        assertFalse("Accessor created from a Field should report isMethod() == false",
                fieldAccessor.isMethod());
    }
}
