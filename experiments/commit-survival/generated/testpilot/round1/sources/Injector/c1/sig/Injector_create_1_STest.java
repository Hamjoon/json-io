package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the static factory method {@code Injector.create(Field, String)}.
 * The test verifies that an {@code Injector} can be created for a private
 * field and that it can successfully inject a value into an instance of the
 * target class.
 */
public class Injector_create_1_STest {

    // Simple class with a private field to be used for injection testing.
    private static class Sample {
        private String secret;
    }

    @Test
    public void testCreate() throws Exception {
        // Obtain the private field 'secret' from the Sample class.
        Field field = Sample.class.getDeclaredField("secret");
        assertNotNull("Field should be found", field);

        // Create an Injector for the field. The unique name is arbitrary but must be non‑null.
        Injector injector = Injector.create(field, "Sample.secret");
        assertNotNull("Injector should not be null", injector);

        // Prepare a target instance and a value to inject.
        Sample target = new Sample();
        String expectedValue = "injected value";

        // Use the injector to set the field value.
        // The Injector API in Json‑io provides an 'inject' method for this purpose.
        injector.inject(target, expectedValue);

        // Verify that the field now holds the injected value.
        field.setAccessible(true);
        Object actualValue = field.get(target);
        assertEquals("The injected value should be present in the target field", expectedValue, actualValue);
    }
}
