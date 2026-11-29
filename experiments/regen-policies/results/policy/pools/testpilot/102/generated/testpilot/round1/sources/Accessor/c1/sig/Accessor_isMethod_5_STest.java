package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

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

        // Create Accessor instances (one for a field, one for a method)
        Accessor fieldAccessor = new Accessor(field);
        Accessor methodAccessor = new Accessor(method);

        // Verify the behaviour of isMethod()
        assertFalse("Accessor created from a Field should report isMethod() == false", fieldAccessor.isMethod());
        assertTrue("Accessor created from a Method should report isMethod() == true", methodAccessor.isMethod());
    }
}
