package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonObject;   // concrete subclass of JsonValue
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#hasId()}.
 *
 * The contract (as documented in the source comment) is:
 * <ul>
 *   <li>A newly created JsonValue has an id of -1 and {@code hasId()} returns {@code false}.</li>
 *   <li>An id of 0 is not considered a valid id – {@code hasId()} returns {@code false}.</li>
 *   <li>Only ids {@code >= 1} are considered valid – {@code hasId()} returns {@code true}.</li>
 * </ul>
 *
 * This single test method verifies all of the above scenarios using reflection to
 * manipulate the private {@code id} field.
 */
public class JsonValue_hasId_17_SDTest {

    @Test
    public void testHasId() throws Exception {
        // Use a concrete subclass of JsonValue (JsonObject) for instantiation.
        JsonValue jsonValue = new JsonObject();

        // Default id should be -1 (invalid)
        assertFalse("Default JsonValue should not have a valid id", jsonValue.hasId());

        // Access the private 'id' field via reflection
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);

        // id = 0  → still invalid
        idField.setInt(jsonValue, 0);
        assertFalse("Id of 0 should not be considered valid", jsonValue.hasId());

        // id = -5 → invalid (negative)
        idField.setInt(jsonValue, -5);
        assertFalse("Negative id should not be considered valid", jsonValue.hasId());

        // id = 1 → first valid id
        idField.setInt(jsonValue, 1);
        assertTrue("Id of 1 should be considered valid", jsonValue.hasId());

        // id = 42 → any positive id is valid
        idField.setInt(jsonValue, 42);
        assertTrue("Positive id should be considered valid", jsonValue.hasId());
    }
}
