package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link Accessor#isMethod()}.
 */
public class Accessor_isMethod_5_SBTest {

    // Simple class used to obtain a Method and a Field via reflection.
    private static class Dummy {
        public void dummyMethod() { /* no‑op */ }
        public int dummyField;
    }

    @Test
    public void testIsMethod() throws Exception {
        // Obtain a Method instance.
        Method method = Dummy.class.getMethod("dummyMethod");
        // Obtain a MethodHandle for the method (required by the current Accessor constructor).
        MethodHandle methodHandle = MethodHandles.lookup().unreflect(method);

        // Obtain a Field instance.
        Field field = Dummy.class.getField("dummyField");

        // Access the (non‑public) constructor of Accessor that matches the current library signature.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(
                Field.class,               // field
                MethodHandle.class,       // methodHandle
                String.class,             // name
                String.class,             // descriptor
                boolean.class,           // isGetter
                boolean.class            // isSetter
        );
        ctor.setAccessible(true);

        // Create an Accessor that wraps the Method.
        Accessor methodAccessor = ctor.newInstance(
                null,          // no field
                methodHandle,  // method handle
                null,          // name (not needed for this test)
                null,          // descriptor (not needed for this test)
                false,         // isGetter
                false          // isSetter
        );

        // Create an Accessor that wraps the Field.
        Accessor fieldAccessor = ctor.newInstance(
                field,         // field
                null,          // no method handle
                null,          // name
                null,          // descriptor
                false,         // isGetter
                false          // isSetter
        );

        // Verify that the accessor created from a Method reports true,
        // while the accessor created from a Field reports false.
        assertTrue("Accessor created from a Method should report isMethod() == true",
                methodAccessor.isMethod());
        assertFalse("Accessor created from a Field should report isMethod() == false",
                fieldAccessor.isMethod());
    }
}
