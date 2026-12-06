package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Injector#create(Field, String)}.
 */
public class Injector_create_1_STest {

    // Simple POJO used for injection testing
    private static class Dummy {
        private int value;
    }

    @Test
    public void testCreate() throws Exception {
        // Arrange – obtain the private field to be injected
        Field field = Dummy.class.getDeclaredField("value");
        assertNotNull("Field should be found", field);

        // Act – create the Injector for the field
        Injector injector = Injector.create(field, "uniqueFieldName");
        assertNotNull("Injector.create should return a non‑null Injector", injector);

        // Use the injector to set a value on a Dummy instance
        Dummy dummy = new Dummy();
        // The field is initially 0
        assertEquals("Initial value should be 0", 0, getFieldValue(dummy, field));

        // Inject a new value
        injector.inject(dummy, 42);

        // Assert – the field value has been changed by the injector
        assertEquals("Injector should have set the field to the injected value", 42, getFieldValue(dummy, field));
    }

    /**
     * Helper that reads the value of a field via reflection (bypassing access checks).
     */
    private static int getFieldValue(Dummy target, Field field) throws IllegalAccessException {
        boolean accessible = field.isAccessible();
        try {
            field.setAccessible(true);
            return (int) field.get(target);
        } finally {
            field.setAccessible(accessible);
        }
    }
}
