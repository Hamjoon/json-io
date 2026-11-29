package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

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
        Accessor fieldAccessor = new Accessor(field);
        assertEquals("Declaring class for field accessor should be Sample",
                Sample.class, fieldAccessor.getDeclaringClass());

        // ----- Test with a method accessor -----
        Method method = Sample.class.getDeclaredMethod("bar");
        Accessor methodAccessor = new Accessor(method);
        assertEquals("Declaring class for method accessor should be Sample",
                Sample.class, methodAccessor.getDeclaringClass());
    }
}
