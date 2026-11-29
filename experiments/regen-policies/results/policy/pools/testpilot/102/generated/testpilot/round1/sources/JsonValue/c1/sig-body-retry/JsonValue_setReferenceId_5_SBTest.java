package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import sun.misc.Unsafe;

/**
 * Tests for {@link JsonValue#setReferenceId(Long)}.
 */
public class JsonValue_setReferenceId_5_SBTest {

    /**
     * Obtains the {@link Unsafe} instance via reflection.
     *
     * @return the Unsafe instance
     * @throws Exception if the Unsafe instance cannot be accessed
     */
    private static Unsafe getUnsafe() throws Exception {
        Field f = Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (Unsafe) f.get(null);
    }

    @Test
    public void testSetReferenceId() throws Exception {
        // Arrange: create a fresh JsonValue instance using Unsafe (JsonValue is abstract).
        Unsafe unsafe = getUnsafe();
        JsonValue jsonValue = (JsonValue) unsafe.allocateInstance(JsonValue.class);

        // Act: set a non‑null reference id.
        Long firstId = 42L;
        jsonValue.setReferenceId(firstId);

        // Use reflection to inspect the private fields.
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        Field finishedField = JsonValue.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);

        // Assert: the internal state reflects the call.
        assertEquals("refId should be set to the supplied value", firstId, refIdField.get(jsonValue));
        assertTrue("isFinished should be true after setting reference id", (Boolean) finishedField.get(jsonValue));

        // Act again: set a null reference id (edge case).
        jsonValue.setReferenceId(null);

        // Assert: refId becomes null but isFinished stays true.
        assertNull("refId should become null when null is supplied", refIdField.get(jsonValue));
        assertTrue("isFinished should remain true after setting null reference id", (Boolean) finishedField.get(jsonValue));
    }
}
