package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getReferenceId_4_SBTest {

    @Test
    public void testGetReferenceId() {
        // JsonValue with a non‑null reference id
        JsonValue withId = new JsonValue("someValue", 42L, false) {};
        assertEquals(Long.valueOf(42L), withId.getReferenceId());

        // JsonValue with a null reference id
        JsonValue withoutId = new JsonValue("otherValue", null, false) {};
        assertNull(withoutId.getReferenceId());
    }
}
