package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getFieldType()}.
 */
public class Accessor_getFieldType_6_STest {

    // Simple class used for reflection in the test
    private static class Sample {
        public int intField;
        private String strField;

        public String getStrField() {
            return strField;
        }
    }

    @Test
    public void testGetFieldType() throws Exception {
        // ----- Test with a Field accessor -----
        Field intField = Sample.class.getDeclaredField("intField");
        Accessor fieldAccessor = new Accessor(intField);
        assertEquals("Field accessor should report the field's type",
                int.class, fieldAccessor.getFieldType());

        // ----- Test with a Method accessor (getter) -----
        Method getter = Sample.class.getDeclaredMethod("getStrField");
        Accessor methodAccessor = new Accessor(getter);
        assertEquals("Method accessor should report the method's return type",
                String.class, methodAccessor.getFieldType());
    }
}
