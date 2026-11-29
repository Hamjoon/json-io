package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests the {@link JsonValue#hasId()} method.
 */
public class JsonValue_hasId_17_SBTest {

    @Test
    public void testHasId() throws Exception {
        // Create a mock of the abstract class that delegates to real methods.
        // This avoids needing a concrete implementation or a public constructor.
        JsonValue jsonValue = Mockito.mock(JsonValue.class, Mockito.CALLS_REAL_METHODS);

        // Access the private 'id' field via reflection.
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);

        // Case 1: id = -5 (should be false)
        idField.setLong(jsonValue, -5L);
        assertFalse("hasId() should return false for negative id", jsonValue.hasId());

        // Case 2: id = 0 (should be false)
        idField.setLong(jsonValue, 0L);
        assertFalse("hasId() should return false for zero id", jsonValue.hasId());

        // Case 3: id = 1 (should be true)
        idField.setLong(jsonValue, 1L);
        assertTrue("hasId() should return true for positive id", jsonValue.hasId());

        // Case 4: id = Long.MAX_VALUE (should be true)
        idField.setLong(jsonValue, Long.MAX_VALUE);
        assertTrue("hasId() should return true for very large positive id", jsonValue.hasId());
    }
}
