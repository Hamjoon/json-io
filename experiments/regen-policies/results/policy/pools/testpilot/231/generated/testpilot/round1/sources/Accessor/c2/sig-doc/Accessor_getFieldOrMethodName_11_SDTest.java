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

    // Simple class used for reflection in the test
    public static class Sample {
        public int myField;
        private String hiddenField;

        public int getMyField() {
            return myField;
        }

        private String getHiddenField() {
            return hiddenField;
        }
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // ----- Test with a public field -----
        Field publicField = Sample.class.getDeclaredField("myField");
        Accessor fieldAccessor = Accessor.create(publicField);
        assertEquals("myField", fieldAccessor.getFieldOrMethodName());

        // ----- Test with a private field -----
        Field privateField = Sample.class.getDeclaredField("hiddenField");
        Accessor privateFieldAccessor = Accessor.create(privateField);
        assertEquals("hiddenField", privateFieldAccessor.getFieldOrMethodName());

        // ----- Test with a public getter method -----
        Method publicGetter = Sample.class.getDeclaredMethod("getMyField");
        Accessor methodAccessor = Accessor.create(publicGetter);
        assertEquals("getMyField", methodAccessor.getFieldOrMethodName());

        // ----- Test with a private getter method -----
        Method privateGetter = Sample.class.getDeclaredMethod("getHiddenField");
        Accessor privateMethodAccessor = Accessor.create(privateGetter);
        assertEquals("getHiddenField", privateMethodAccessor.getFieldOrMethodName());
    }
}
