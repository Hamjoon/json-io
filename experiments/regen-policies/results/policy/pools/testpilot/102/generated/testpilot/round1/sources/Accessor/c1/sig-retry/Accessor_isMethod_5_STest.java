package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#isMethod()}.
 */
public class Accessor_isMethod_5_STest {

    @Test
    public void testIsMethod() throws Exception {
        // Sample class with a field and a method
        class Sample {
            public String field;
            public String getField() { return field; }
        }

        // Obtain reflective objects
        Field field = Sample.class.getDeclaredField("field");
        Method method = Sample.class.getDeclaredMethod("getField");

        // -----------------------------------------------------------------
        // The Accessor class does not expose a public constructor that takes
        // only a Field or only a Method.  It has a package‑private constructor
        // with the following signature (as indicated by the compilation error):
        //
        //   Accessor(Field field,
        //            MethodHandle handle,
        //            String name,
        //            String type,
        //            boolean isMethod,
        //            boolean isStatic)
        //
        // We obtain that constructor via reflection, make it accessible and
        // instantiate the required Accessor objects supplying the appropriate
        // arguments.
        // -----------------------------------------------------------------
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(
                Field.class,
                MethodHandle.class,
                String.class,
                String.class,
                boolean.class,
                boolean.class);
        ctor.setAccessible(true);

        // Accessor representing a field (isMethod = false, isStatic = false)
        Accessor fieldAccessor = ctor.newInstance(
                field,                 // the Field
                null,                  // no MethodHandle for a field
                "field",               // logical name
                null,                  // type information not needed for this test
                false,                 // isMethod
                false);                // isStatic

        // Accessor representing a method (isMethod = true, isStatic = false)
        MethodHandle methodHandle = MethodHandles.lookup().unreflect(method);
        Accessor methodAccessor = ctor.newInstance(
                null,                  // no Field for a method
                methodHandle,          // MethodHandle for the method
                "getField",            // logical name
                null,                  // type information not needed for this test
                true,                  // isMethod
                false);                // isStatic

        // Verify the behaviour of isMethod()
        assertFalse("Accessor created from a Field should report isMethod() == false",
                fieldAccessor.isMethod());
        assertTrue("Accessor created from a Method should report isMethod() == true",
                methodAccessor.isMethod());
    }
}
