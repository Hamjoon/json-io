package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.invoke.MethodHandle;

/**
 * Tests the {@link Injector#create(Field, String)} factory method.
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

        // The implementation for a non‑final, accessible field should use a MethodHandle.
        // The private field that stores the handle is named "handle" in the source.
        Field handleField = Injector.class.getDeclaredField("handle");
        handleField.setAccessible(true);
        Object handleObj = handleField.get(injector);
        assertNotNull("Injector should have a MethodHandle for non‑final fields", handleObj);
        assertTrue("Stored handle must be a MethodHandle", handleObj instanceof MethodHandle);
    }
}
