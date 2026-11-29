package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Injector#create(Field, String, String)}.
 */
public class Injector_create_2_STest {

    // Simple class used for reflection‑based injection tests.
    private static class Dummy {
        private String hidden;
    }

    @Test
    public void testCreate() throws Exception {
        // ------------------------------------------------------------
        // 1. Normal usage – create an injector for a private field and
        //    verify that it can set the field value on an instance.
        // ------------------------------------------------------------
        Field field = Dummy.class.getDeclaredField("hidden");
        // The method name and unique field name are optional for this test,
        // so we pass null for both.
        Injector injector = Injector.create(field, null, null);
        assertNotNull("Injector should not be null", injector);

        Dummy instance = new Dummy();
        // Use the injector to set the value.
        injector.inject(instance, "injectedValue");

        // Verify that the private field now holds the injected value.
        field.setAccessible(true);
        Object actual = field.get(instance);
        assertEquals("The field should contain the injected value", "injectedValue", actual);

        // ------------------------------------------------------------
        // 2. Error handling – passing a null Field should result in a
        //    JsonIoException (the contract of Injector.create).
        // ------------------------------------------------------------
        try {
            Injector.create(null, "anyMethod", "anyUniqueName");
            fail("Expected JsonIoException when creating an Injector with a null Field");
        } catch (JsonIoException e) {
            // Expected exception – verify that the message mentions the null field.
            assertTrue("Exception message should mention 'field' or 'null'",
                    e.getMessage().toLowerCase().contains("field"));
        }
    }
}
