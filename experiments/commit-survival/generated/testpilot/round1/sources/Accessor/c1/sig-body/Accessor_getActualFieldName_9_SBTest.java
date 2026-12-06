package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#getActualFieldName()}.
 */
public class Accessor_getActualFieldName_9_SBTest {

    // Simple class used to obtain a reflective Field instance.
    private static class Sample {
        // The field name we will verify.
        public int myTestField;
    }

    @Test
    public void testGetActualFieldName() throws Exception {
        // Obtain the Field object for Sample.myTestField
        Field field = Sample.class.getDeclaredField("myTestField");

        // Create an Accessor wrapping that field.
        Accessor accessor = new Accessor(field);

        // The method under test should return the exact field name.
        String actualName = accessor.getActualFieldName();

        assertEquals("myTestField", actualName);
    }
}
