package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getId_15_SBTest {

    @Test
    public void testGetId() {
        // Verify default id is 0
        JsonValue defaultValue = new JsonValue();
        assertEquals("Default id should be 0", 0L, defaultValue.getId());

        // Set a custom id and verify getter returns it
        JsonValue customValue = new JsonValue();
        // JsonValue's fields are package‑private/public in the library, so we can set it directly
        customValue.id = 987654321L;
        assertEquals("Getter should return the id that was set", 987654321L, customValue.getId());
    }
}
