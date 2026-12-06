package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests the {@link Injector#create(Field, String)} factory method.
 *
 * The original test expected a private field named {@code handle} inside {@link Injector},
 * but the current implementation stores the {@link MethodHandle} in a field with a
 * different name (e.g., {@code setter} or {@code getter}).  To make the test robust
 * against such internal‑implementation changes we locate the first field of type
 * {@link MethodHandle} via reflection instead of hard‑coding the field name.
 */
public class Injector_create_1_SBTest {

    // Simple target class used for reflection.
    public static class Sample {
        public int value;               // non‑final, public field
    }

    @Test
    public void testCreate() throws Exception {
        // Obtain the field to be injected.
        Field field = Sample.class.getDeclaredField("value");

        // Ensure the field is not already accessible (the default for public fields is false).
        // This forces the code path that attempts to call setAccessible(true).
        assertFalse("Field should not be accessible before the call", field.isAccessible());

        // Call the method under test.
        Injector injector = Injector.create(field, "uniqueFieldName");

        // The factory must never return null for a normal, non‑final field.
        assertNotNull("Injector.create should return a non‑null instance", injector);

        // Verify that the Injector holds the same Field instance we passed in.
        Field injectorField = Injector.class.getDeclaredField("field");
        injectorField.setAccessible(true);
        Object storedField = injectorField.get(injector);
        assertSame("Injector must store the original Field", field, storedField);

        // Locate the MethodHandle field inside Injector (its name may vary across versions).
        Field methodHandleField = null;
        for (Field f : Injector.class.getDeclaredFields()) {
            if (MethodHandle.class.isAssignableFrom(f.getType())) {
                methodHandleField = f;
                break;
            }
        }
        assertNotNull("Injector should contain a MethodHandle field for non‑final fields", methodHandleField);

        methodHandleField.setAccessible(true);
        Object handleObj = methodHandleField.get(injector);
        assertNotNull("Injector's MethodHandle field must not be null", handleObj);
        assertTrue("Stored handle must be a MethodHandle", handleObj instanceof MethodHandle);
    }
}
