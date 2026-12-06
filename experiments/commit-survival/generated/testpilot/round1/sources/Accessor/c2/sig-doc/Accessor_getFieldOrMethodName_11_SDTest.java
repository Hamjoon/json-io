package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getFieldOrMethodName()}.
 */
public class Accessor_getFieldOrMethodName_11_SDTest {

    // Simple POJO used for reflection in the test
    private static class Sample {
        private String value;

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // ----- Test with a field -----
        Field field = Sample.class.getDeclaredField("value");
        // The Accessor class in json‑io provides a constructor that accepts a Field.
        Accessor fieldAccessor = new Accessor(field);
        assertEquals("value", fieldAccessor.getFieldOrMethodName());

        // ----- Test with a method -----
        Method method = Sample.class.getDeclaredMethod("getValue");
        // The Accessor class also provides a constructor that accepts a Method.
        Accessor methodAccessor = new Accessor(method);
        assertEquals("getValue", methodAccessor.getFieldOrMethodName());
    }
}
