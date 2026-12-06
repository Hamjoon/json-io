package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link Accessor#isMethod()}.
 */
public class Accessor_isMethod_5_STest {

    // Simple class used for reflection in the test
    private static class Sample {
        public int value;

        public void doSomething() {
            // no‑op
        }
    }

    @Test
    public void testIsMethod() throws Exception {
        // Obtain a Field and a Method from the Sample class
        Field field = Sample.class.getDeclaredField("value");
        Method method = Sample.class.getDeclaredMethod("doSomething");

        // Build a MethodHandle for the field (getter) and the method
        MethodHandle fieldGetter = MethodHandles.lookup().unreflectGetter(field);
        MethodHandle methodHandle = MethodHandles.lookup().unreflect(method);

        // Create Accessor instances using the constructor required by the library
        Accessor fieldAccessor = new Accessor(
                field,                     // the reflected field
                fieldGetter,               // handle for the field
                field.getName(),           // member name
                field.getDeclaringClass().getName(), // declaring class name
                false,                     // isMethod = false
                Modifier.isStatic(field.getModifiers()) // isStatic
        );

        Accessor methodAccessor = new Accessor(
                null,                      // no field for a method accessor
                methodHandle,              // handle for the method
                method.getName(),          // member name
                method.getDeclaringClass().getName(), // declaring class name
                true,                      // isMethod = true
                Modifier.isStatic(method.getModifiers()) // isStatic
        );

        // Verify that isMethod() correctly distinguishes between them
        assertThat("Field accessor should report isMethod() == false",
                fieldAccessor.isMethod(), Matchers.is(false));

        assertThat("Method accessor should report isMethod() == true",
                methodAccessor.isMethod(), Matchers.is(true));
    }
}
