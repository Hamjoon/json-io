package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getFieldOrMethodName()}.
 */
public class Accessor_getFieldOrMethodName_11_STest {

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // Sample class with a public field and a public method.
        class Sample {
            public String myField;
            public void myMethod() {}
        }

        // Obtain the reflective objects.
        Field field = Sample.class.getField("myField");
        Method method = Sample.class.getMethod("myMethod");

        // Create Accessor instances via the (presumed) static factory methods.
        Accessor fieldAccessor = Accessor.getAccessor(field);
        Accessor methodAccessor = Accessor.getAccessor(method);

        // Verify that the accessor returns the correct member name.
        assertEquals("myField", fieldAccessor.getFieldOrMethodName());
        assertEquals("myMethod", methodAccessor.getFieldOrMethodName());
    }
}
