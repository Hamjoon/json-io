package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;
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
        Accessor fieldAccessor = new Accessor(field);
        assertFalse("Accessor constructed from a Field should report isMethod() == false",
                fieldAccessor.isMethod());

        // --------------------------------------------------------------------
        // Create an Accessor from a Method and verify isMethod() == true.
        // --------------------------------------------------------------------
        Method method = Dummy.class.getDeclaredMethod("method");
        Accessor methodAccessor = new Accessor(method);
        assertTrue("Accessor constructed from a Method should report isMethod() == true",
                methodAccessor.isMethod());
    }
}
