package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hasValue_11_SBTest {

    @Test
    public void testHasValue() {
        // 1. Empty JsonObject – should be false
        JsonObject empty = new JsonObject();
        assertFalse("Empty JsonObject must not have a value", empty.hasValue());

        // 2. JsonObject with only the VALUE key – should be true
        JsonObject onlyValue = new JsonObject();
        onlyValue.put("value", "the only entry");
        assertTrue("JsonObject with only the 'value' key must report hasValue()", onlyValue.hasValue());

        // 3. JsonObject with VALUE key plus another entry – should be false
        JsonObject valueAndExtra = new JsonObject();
        valueAndExtra.put("value", "the value");
        valueAndExtra.put("extra", 42);
        assertFalse("JsonObject with 'value' and another key must not report hasValue()", valueAndExtra.hasValue());

        // 4. JsonObject with a non‑VALUE key – should be false
        JsonObject otherKey = new JsonObject();
        otherKey.put("other", "something");
        assertFalse("JsonObject without the 'value' key must not report hasValue()", otherKey.hasValue());
    }
}
