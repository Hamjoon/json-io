package com.cedarsoftware.io.reflect;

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
public class Accessor_isMethod_5_SBTest {

    // Simple bean used for reflection.
    private static class TestBean {
        public String value;

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testIsMethod() throws Exception {
        // Obtain a Method and a Field from the test bean.
        Method getter = TestBean.class.getDeclaredMethod("getValue");
        Field field = TestBean.class.getDeclaredField("value");

        // The current Accessor constructor requires a full set of arguments.
        // Use reflection to invoke that constructor with the appropriate values.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(
                Field.class,
                MethodHandle.class,
                String.class,
                String.class,
                boolean.class,
                boolean.class);
        ctor.setAccessible(true);

        // Build an Accessor that represents a method.
        MethodHandle getterHandle = MethodHandles.lookup().unreflect(getter);
        Accessor methodAccessor = ctor.newInstance(
                null,                     // no backing field
                getterHandle,            // method handle for the getter
                getter.getName(),        // accessor name
                getter.getReturnType().getName(), // type name
                true,                    // isGetter flag
                false);                  // isSetter flag

        // Build an Accessor that represents a field.
        Accessor fieldAccessor = ctor.newInstance(
                field,                   // backing field
                null,                    // no method handle
                field.getName(),         // accessor name
                field.getType().getName(), // type name
                false,                   // isGetter flag (irrelevant for field)
                false);                  // isSetter flag (irrelevant for field)

        // Verify that the accessor created from a Method reports true,
        // and the accessor created from a Field reports false.
        assertTrue("Accessor created from a Method should report isMethod() == true",
                methodAccessor.isMethod());
        assertFalse("Accessor created from a Field should report isMethod() == false",
                fieldAccessor.isMethod());
    }
}
