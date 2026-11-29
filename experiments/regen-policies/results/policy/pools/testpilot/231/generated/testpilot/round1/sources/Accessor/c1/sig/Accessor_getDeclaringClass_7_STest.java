package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getDeclaringClass()}.
 */
public class Accessor_getDeclaringClass_7_STest {

    // Simple class used for reflection in the test
    private static class Sample {
        private int value;

        public void setValue(int v) { this.value = v; }
    }

    @Test
    public void testGetDeclaringClass() throws Exception {
        // ----- Test with a field accessor -----
        Field field = Sample.class.getDeclaredField("value");
        Accessor fieldAccessor = Accessor.get(field);
        assertNotNull("Accessor for field should not be null", fieldAccessor);
        assertEquals("Declaring class for field accessor is incorrect",
                Sample.class, fieldAccessor.getDeclaringClass());

        // ----- Test with a method accessor -----
        Method method = Sample.class.getDeclaredMethod("setValue", int.class);
        Accessor methodAccessor = Accessor.get(method);
        assertNotNull("Accessor for method should not be null", methodAccessor);
        assertEquals("Declaring class for method accessor is incorrect",
                Sample.class, methodAccessor.getDeclaringClass());
    }
}
