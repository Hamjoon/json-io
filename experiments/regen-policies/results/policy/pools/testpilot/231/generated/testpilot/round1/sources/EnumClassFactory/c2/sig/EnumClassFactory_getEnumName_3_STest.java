package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnumClassFactory_getEnumName_3_STest {

    /**
     * Sub‑class that makes the protected {@code getEnumName} method visible for testing.
     */
    private static class TestableEnumClassFactory extends EnumClassFactory {
        String exposeGetEnumName(JsonObject jObj) {
            return super.getEnumName(jObj);
        }
    }

    @Test
    public void testGetEnumName() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();

        // Case 1: JsonObject contains the expected "$enum" entry – should be returned unchanged.
        JsonObject withEnum = new JsonObject();
        withEnum.put("$enum", "SAMPLE_VALUE");
        String result = factory.exposeGetEnumName(withEnum);
        assertEquals("SAMPLE_VALUE", result);

        // Case 2: JsonObject does not contain the "$enum" key – method should return null.
        JsonObject withoutEnum = new JsonObject(); // empty
        assertNull(factory.exposeGetEnumName(withoutEnum));

        // Case 3: JsonObject contains "$enum" but the value is not a String – should also return null.
        JsonObject nonStringEnum = new JsonObject();
        nonStringEnum.put("$enum", 12345); // not a String
        assertNull(factory.exposeGetEnumName(nonStringEnum));
    }
}
