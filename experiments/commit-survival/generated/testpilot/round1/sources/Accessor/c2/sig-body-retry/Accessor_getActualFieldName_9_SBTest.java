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

        // Find a constructor of Accessor that accepts a Field as its first argument.
        // The exact signature of Accessor's constructor is not part of the public API,
        // so we locate any suitable constructor via reflection.
        Constructor<?>[] constructors = Accessor.class.getDeclaredConstructors();
        Constructor<?> targetCtor = null;
        for (Constructor<?> ctor : constructors) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length > 0 && params[0] == Field.class) {
                targetCtor = ctor;
                break;
            }
        }
        assertNotNull("No suitable Accessor constructor found", targetCtor);
        targetCtor.setAccessible(true);

        // Prepare arguments: first argument is the field, the rest are null.
        Object[] args = new Object[targetCtor.getParameterTypes().length];
        args[0] = field;
        for (int i = 1; i < args.length; i++) {
            args[i] = null; // getter, setter, etc. – not needed for this test
        }

        // Instantiate the Accessor.
        Accessor accessor = (Accessor) targetCtor.newInstance(args);

        // Verify that getActualFieldName returns the exact name of the underlying field.
        String actualFieldName = accessor.getActualFieldName();
        assertEquals("myField", actualFieldName);
    }
}
