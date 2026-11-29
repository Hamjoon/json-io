package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Test for {@link Accessor#getActualFieldName()}.
 */
public class Accessor_getActualFieldName_9_SBTest {

    // Simple class used only to obtain a Field instance for the test.
    private static class Sample {
        private String myField;
    }

    @Test
    public void testGetActualFieldName() throws Exception {
        // Obtain the private field "myField" from the Sample class.
        Field field = Sample.class.getDeclaredField("myField");

        // Accessor does not have a public constructor; use reflection to invoke the
        // package‑private (or private) constructor that takes a Field, a getter Method,
        // and a setter Method.  Passing null for getter and setter is acceptable for
        // this test because we only care about the field name handling.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class, Method.class, Method.class);
        ctor.setAccessible(true);
        Accessor accessor = ctor.newInstance(field, null, null);

        // Verify that getActualFieldName returns the exact name of the underlying field.
        String actualFieldName = accessor.getActualFieldName();
        assertEquals("myField", actualFieldName);
    }
}
