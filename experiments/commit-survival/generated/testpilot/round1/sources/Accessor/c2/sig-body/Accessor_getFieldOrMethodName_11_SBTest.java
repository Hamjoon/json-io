package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getFieldOrMethodName()}.
 */
public class Accessor_getFieldOrMethodName_11_SBTest {

    // Simple class used to obtain a field and a method via reflection.
    private static class Sample {
        public int myField;
        public void myMethod() {}
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // Obtain the reflective objects.
        Field field = Sample.class.getDeclaredField("myField");
        Method method = Sample.class.getDeclaredMethod("myMethod");

        // Create Accessor instances for each.
        Accessor fieldAccessor = new Accessor(field);
        Accessor methodAccessor = new Accessor(method);

        // Verify that the accessor returns the correct name.
        assertEquals("myField", fieldAccessor.getFieldOrMethodName());
        assertEquals("myMethod", methodAccessor.getFieldOrMethodName());
    }
}
