package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.invoke.MethodHandle;

/**
 * Tests for {@link Accessor#getActualFieldName()}.
 */
public class Accessor_getActualFieldName_9_SBTest {

    // Simple class used only for reflection in the test.
    private static class Sample {
        // The field name we will verify.
        private String myField;
    }

    @Test
    public void testGetActualFieldName() throws Exception {
        // Obtain the Field object for Sample.myField
        Field field = Sample.class.getDeclaredField("myField");

        // The Accessor constructor requires several arguments.  We only need a valid
        // instance for the purpose of this test, so we pass null/false for the
        // non‑essential parameters.
        Accessor accessor = Accessor.class
                .getDeclaredConstructor(Field.class,
                                         MethodHandle.class,
                                         String.class,
                                         String.class,
                                         boolean.class,
                                         boolean.class)
                .newInstance(field,
                             null,          // MethodHandle (not needed for this test)
                             null,          // name (optional)
                             null,          // property name (optional)
                             false,         // isGetter flag
                             false);        // isSetter flag

        // Verify that getActualFieldName returns the exact name of the underlying field.
        assertEquals("myField", accessor.getActualFieldName());
    }
}
