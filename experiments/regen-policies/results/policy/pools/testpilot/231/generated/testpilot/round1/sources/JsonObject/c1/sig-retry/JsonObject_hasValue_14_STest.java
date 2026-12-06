package com.cedarsoftware.io;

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

        // Setting the value to null does NOT clear the hasValue flag – it only changes the stored value.
        // Verify that hasValue() stays true but the stored value is now null.
        empty.setValue(null);
        assertTrue("hasValue() should remain true after setting a null value", empty.hasValue());
        assertNull("getValue() should return null after setting a null value", empty.getValue());

        // Verify that a JsonObject constructed with a value reports true immediately
        JsonObject withValue = new JsonObject();
        withValue.setValue(12345);
        assertTrue("hasValue() should be true for a newly created object with a value", withValue.hasValue());
    }
}
