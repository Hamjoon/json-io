package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hasValue_14_SBTest {

    @Test
    public void testHasValue() {
        // 1. Empty JsonObject – should be false
        JsonObject empty = new JsonObject();
        assertFalse("Empty JsonObject must not have a value", empty.hasValue());

        // 2. JsonObject with a single entry whose key is the VALUE constant – should be true
        JsonObject singleValue = new JsonObject();
        // The constant VALUE is defined inside JsonObject; use reflection if it is not public
        String valueKey;
        try {
            valueKey = (String) JsonObject.class.getDeclaredField("VALUE")
                    .get(null);
        } catch (Exception e) {
            // Fallback to the literal that the library uses
            valueKey = "value";
        }
        singleValue.put(valueKey, "some data");
        assertTrue("JsonObject with only the VALUE key must report hasValue() == true", singleValue.hasValue());

        // 3. JsonObject with the VALUE key plus another entry – should be false
        JsonObject withExtra = new JsonObject();
        withExtra.put(valueKey, "some data");
        withExtra.put("extra", 123);
        assertFalse("JsonObject with VALUE key and additional entries must report hasValue() == false", withExtra.hasValue());

        // 4. JsonObject with a single entry but a different key – should be false
        JsonObject singleOther = new JsonObject();
        singleOther.put("otherKey", "data");
        assertFalse("JsonObject with a single non‑VALUE key must report hasValue() == false", singleOther.hasValue());
    }
}
