package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hasValue_14_STest {

    @Test
    public void testHasValue() {
        // JsonObject with no value should report false
        JsonObject empty = new JsonObject();
        assertFalse("hasValue() should be false when value is null", empty.hasValue());

        // Set a non‑null value and verify hasValue() becomes true
        empty.setValue("some string");
        assertTrue("hasValue() should be true after a non‑null value is set", empty.hasValue());

        // Reset the value to null and verify hasValue() returns false again
        empty.setValue(null);
        assertFalse("hasValue() should be false after the value is cleared", empty.hasValue());

        // Verify that a JsonObject constructed with a value reports true immediately
        JsonObject withValue = new JsonObject();
        withValue.setValue(12345);
        assertTrue("hasValue() should be true for a newly created object with a value", withValue.hasValue());
    }
}
