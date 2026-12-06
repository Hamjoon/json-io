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

        // Case 1: JsonObject contains the expected "$enum" entry as a JsonObject with a "name" field –
        // should be returned unchanged.
        JsonObject enumInfo = new JsonObject();
        enumInfo.put("name", "SAMPLE_VALUE");
        JsonObject withEnum = new JsonObject();
        withEnum.put("$enum", enumInfo);
        String result = factory.exposeGetEnumName(withEnum);
        assertEquals("SAMPLE_VALUE", result);

        // Case 2: JsonObject does not contain the "$enum" key – method should return null.
        JsonObject withoutEnum = new JsonObject(); // empty
        assertNull(factory.exposeGetEnumName(withoutEnum));

        // Case 3: JsonObject contains "$enum" but the inner "name" value is not a String – should also return null.
        JsonObject badEnumInfo = new JsonObject();
        badEnumInfo.put("name", 12345); // not a String
        JsonObject nonStringEnum = new JsonObject();
        nonStringEnum.put("$enum", badEnumInfo);
        assertNull(factory.exposeGetEnumName(nonStringEnum));
    }
}
