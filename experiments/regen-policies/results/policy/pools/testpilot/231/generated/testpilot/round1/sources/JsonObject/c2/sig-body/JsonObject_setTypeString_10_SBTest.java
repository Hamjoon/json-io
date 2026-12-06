package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_setTypeString_10_SBTest {

    @Test
    public void testSetTypeString() {
        // Arrange: create a JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // Act & Assert: set a regular non‑empty type string
        jsonObject.setTypeString("my.custom.Type");
        assertEquals("my.custom.Type", jsonObject.getTypeString());

        // Act & Assert: set an empty string – should be stored as‑is
        jsonObject.setTypeString("");
        assertEquals("", jsonObject.getTypeString());

        // Act & Assert: set null – the internal field should become null
        jsonObject.setTypeString(null);
        assertNull(jsonObject.getTypeString());
    }
}
