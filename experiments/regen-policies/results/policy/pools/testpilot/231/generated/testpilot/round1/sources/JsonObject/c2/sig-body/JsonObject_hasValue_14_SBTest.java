package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hasValue_14_SBTest {

    @Test
    public void testHasValue() {
        // Case 1: JsonObject with a single entry whose key is the VALUE constant
        JsonObject withValue = new JsonObject();
        // The JsonObject implementation uses the string "value" as the key for a single-value object.
        // Using the literal "value" works even if the constant is not publicly accessible.
        withValue.put("value", "some data");
        assertTrue("hasValue() should return true when size is 1 and the key is \"value\"",
                withValue.hasValue());

        // Case 2: JsonObject with a different single key – should be false
        JsonObject withOtherKey = new JsonObject();
        withOtherKey.put("other", 123);
        assertFalse("hasValue() should return false when the single key is not \"value\"",
                withOtherKey.hasValue());

        // Case 3: JsonObject with more than one entry – should be false even if it contains the VALUE key
        JsonObject withMultiple = new JsonObject();
        withMultiple.put("value", "first");
        withMultiple.put("extra", "second");
        assertFalse("hasValue() should return false when size > 1, even if it contains the \"value\" key",
                withMultiple.hasValue());

        // Case 4: Empty JsonObject – should be false
        JsonObject empty = new JsonObject();
        assertFalse("hasValue() should return false for an empty JsonObject",
                empty.hasValue());
    }
}
