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

        // Provide non‑null method and unique field names to satisfy
        // Injector.create's internal checks (it calls String.startsWith on them).
        String methodName = "setHidden";      // arbitrary, just non‑null
        String uniqueFieldName = "hidden";    // arbitrary, just non‑null

        Injector injector = Injector.create(field, methodName, uniqueFieldName);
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
            // Still supply valid method and unique names; only the field is null.
            Injector.create(null, methodName, uniqueFieldName);
            fail("Expected JsonIoException when creating an Injector with a null Field");
        } catch (JsonIoException e) {
            // Expected exception – verify that the message mentions the null field.
            assertTrue("Exception message should mention 'field' or 'null'",
                    e.getMessage().toLowerCase().contains("field"));
        }
    }
}
