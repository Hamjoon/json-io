package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Injector#inject(Object, Object)}.
 */
public class Injector_inject_3_STest {

    // Simple class with a private field to be injected.
    private static class SimpleTarget {
        private String hidden;
    }

    @Test
    public void testInject() throws Exception {
        // Arrange – create a target instance and obtain the private field.
        SimpleTarget target = new SimpleTarget();
        Field field = SimpleTarget.class.getDeclaredField("hidden");

        // The Injector class (from Json‑io) expects a more complex constructor.
        // Use the constructor that takes (Field, String, String, boolean) – the extra
        // parameters are not needed for this simple injection test, so we pass nulls
        // and false.
        Injector injector = new Injector(field, null, null, false);

        // Act – inject a compatible value.
        injector.inject(target, "injected value");

        // Assert – the private field now holds the injected value.
        field.setAccessible(true);
        assertEquals("injected value", field.get(target));

        // Act – inject a null value (should be allowed for reference types).
        injector.inject(target, null);
        assertNull(field.get(target));

        // Act & Assert – injecting an incompatible type must throw JsonIoException.
        try {
            injector.inject(target, 12345); // int cannot be assigned to String field
            fail("Expected JsonIoException due to type mismatch");
        } catch (JsonIoException e) {
            // The exception message should mention the field name or type mismatch.
            assertTrue(e.getMessage().contains("hidden") ||
                       e.getMessage().toLowerCase().contains("type"));
        }
    }
}
