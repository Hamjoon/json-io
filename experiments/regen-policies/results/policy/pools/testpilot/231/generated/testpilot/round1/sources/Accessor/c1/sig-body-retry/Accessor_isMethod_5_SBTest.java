package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the {@link Accessor#isMethod()} implementation.
 *
 * The test creates two {@link Accessor} instances – one from a {@link Field}
 * and one from a {@link Method} – and verifies that {@code isMethod()} returns
 * {@code false} for the field‑based accessor and {@code true} for the method‑based
 * accessor.
 */
public class Accessor_isMethod_5_SBTest {

    @Test
    public void testIsMethod() throws Exception {
        // --------------------------------------------------------------------
        // Helper class containing a field and a method for reflection.
        // --------------------------------------------------------------------
        class Dummy {
            public int field;
            public void method() { }
        }

        // --------------------------------------------------------------------
        // Create an Accessor from a Field and verify isMethod() == false.
        // --------------------------------------------------------------------
        Field field = Dummy.class.getDeclaredField("field");
        // The Accessor constructor expects: Field, MethodHandle, name, type, isMethod, isStatic
        Accessor fieldAccessor = new Accessor(
                field,                     // the reflected field
                null,                      // no MethodHandle for a field accessor
                field.getName(),           // accessor name
                field.getType().getName(), // accessor type
                false,                     // not a method
                false);                    // not static (instance field)

        assertFalse("Accessor constructed from a Field should report isMethod() == false",
                fieldAccessor.isMethod());

        // --------------------------------------------------------------------
        // Create an Accessor from a Method and verify isMethod() == true.
        // --------------------------------------------------------------------
        Method method = Dummy.class.getDeclaredMethod("method");
        // Obtain a MethodHandle for the method (required by the Accessor constructor)
        MethodHandle methodHandle = MethodHandles.lookup().unreflect(method);

        Accessor methodAccessor = new Accessor(
                null,                       // no Field for a method accessor
                methodHandle,               // MethodHandle for the method
                method.getName(),           // accessor name
                method.getReturnType().getName(), // accessor type (void -> "void")
                true,                       // this accessor represents a method
                false);                     // not static (instance method)

        assertTrue("Accessor constructed from a Method should report isMethod() == true",
                methodAccessor.isMethod());
    }
}
