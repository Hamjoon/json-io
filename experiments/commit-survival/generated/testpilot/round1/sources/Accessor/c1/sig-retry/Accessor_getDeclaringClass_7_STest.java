package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Accessor_getDeclaringClass_7_STest {

    // Simple class used for reflection tests
    private static class Sample {
        public int foo;
        public void bar() {}
    }

    @Test
    public void testGetDeclaringClass() throws Exception {
        // ----- Test with a field accessor -----
        Field field = Sample.class.getDeclaredField("foo");
        // The Accessor constructor expects: Field, MethodHandle, String name, String type, boolean isGetter, boolean isSetter
        Accessor fieldAccessor = new Accessor(
                field,
                (MethodHandle) null,
                field.getName(),
                field.getType().getName(),
                false,
                false);
        assertEquals("Declaring class for field accessor should be Sample",
                Sample.class, fieldAccessor.getDeclaringClass());

        // ----- Test with a method accessor -----
        Method method = Sample.class.getDeclaredMethod("bar");
        // For a method accessor the first argument (Field) is null.
        Accessor methodAccessor = new Accessor(
                null,
                (MethodHandle) null,
                method.getName(),
                method.getReturnType().getName(),
                false,
                false);
        assertEquals("Declaring class for method accessor should be Sample",
                Sample.class, methodAccessor.getDeclaringClass());
    }
}
