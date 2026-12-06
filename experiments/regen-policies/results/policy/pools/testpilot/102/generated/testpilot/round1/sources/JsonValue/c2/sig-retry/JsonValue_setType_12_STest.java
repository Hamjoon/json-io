package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import org.mockito.Mockito;

/**
 * Tests for {@link JsonValue#setType(java.lang.reflect.Type)}.
 */
public class JsonValue_setType_12_STest {

    @Test
    public void testSetType() {
        // Create a JsonValue instance via a Mockito mock that calls real methods.
        // This works even if JsonValue is abstract because the mock provides
        // concrete implementations for any abstract members.
        JsonValue jsonValue = Mockito.mock(JsonValue.class, Mockito.CALLS_REAL_METHODS);

        // By default the type should be null.
        assertNull("Initial type should be null", jsonValue.getType());

        // Set a concrete type and verify it is stored.
        jsonValue.setType(String.class);
        assertEquals("Type should be String.class after setting it", String.class, jsonValue.getType());

        // Change the type to another concrete class (List) and verify.
        jsonValue.setType(List.class);
        assertEquals("Type should be List.class after changing it", List.class, jsonValue.getType());

        // Setting the type back to null should clear the stored type.
        jsonValue.setType(null);
        assertNull("Type should be null after setting it to null", jsonValue.getType());
    }
}
