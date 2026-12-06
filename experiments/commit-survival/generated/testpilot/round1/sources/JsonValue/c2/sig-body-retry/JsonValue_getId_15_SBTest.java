package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;

/**
 * Fixed test for {@link JsonValue#getId()}.
 * <p>
 * {@code JsonValue} is abstract, so we create a minimal concrete subclass
 * that implements the required abstract methods.  The subclass lives inside
 * the test class and therefore has access to the package‑private {@code id}
 * field, allowing us to set it directly.
 */
public class JsonValue_getId_15_SBTest {

    /** Minimal concrete implementation of the abstract {@link JsonValue}. */
    private static class ConcreteJsonValue extends JsonValue {
        @Override
        public void write(JsonWriter writer) throws IOException {
            // No‑op implementation – not needed for this test.
        }

        @Override
        public JsonValue deepCopy() {
            // Return a simple copy; the actual content is irrelevant for the test.
            ConcreteJsonValue copy = new ConcreteJsonValue();
            copy.id = this.id;
            return copy;
        }
    }

    @Test
    public void testGetId() {
        // Verify default id is 0
        JsonValue defaultValue = new ConcreteJsonValue();
        assertEquals("Default id should be 0", 0L, defaultValue.getId());

        // Set a custom id and verify getter returns it
        JsonValue customValue = new ConcreteJsonValue();
        // The field {@code id} is package‑private, so we can set it directly.
        customValue.id = 987654321L;
        assertEquals("Getter should return the id that was set", 987654321L, customValue.getId());
    }
}
