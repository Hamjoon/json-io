package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the {@link Injector#getName()} method.
 */
public class Injector_getName_5_STest {

    // Simple class used to obtain reflective members for testing.
    static class Sample {
        public String myField;
        public void myMethod() {}
    }

    @Test
    public void testGetName() throws Exception {
        // Test with a field
        Field field = Sample.class.getField("myField");
        // Use the constructor that accepts a Field and placeholder values for the other parameters.
        Injector fieldInjector = new Injector(field, null, "myField", "myField");
        assertEquals("myField", fieldInjector.getName());

        // Test with a method
        Method method = Sample.class.getMethod("myMethod");
        // Use the constructor that accepts a Field (null) and the Method as the second argument.
        Injector methodInjector = new Injector(null, method, "myMethod", "myMethod");
        assertEquals("myMethod", methodInjector.getName());
    }
}
