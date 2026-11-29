package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getFieldOrMethodName()}.
 */
public class Accessor_getFieldOrMethodName_11_SBDTest {

    // Simple class used for reflection in the test
    private static class Sample {
        public int myField;

        public int getMyField() {
            return myField;
        }
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // ----- Test with a field -----
        Field field = Sample.class.getDeclaredField("myField");
        Accessor fieldAccessor = Accessor.create(field);
        assertNotNull("Accessor for field should not be null", fieldAccessor);
        assertEquals("myField", fieldAccessor.getFieldOrMethodName());

        // ----- Test with a method -----
        Method method = Sample.class.getDeclaredMethod("getMyField");
        Accessor methodAccessor = Accessor.create(method);
        assertNotNull("Accessor for method should not be null", methodAccessor);
        assertEquals("getMyField", methodAccessor.getFieldOrMethodName());
    }
}
