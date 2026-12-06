package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class EnumClassFactory_getEnumName_3_SBTest {

    /**
     * Helper subclass that makes the protected {@code getEnumName} method visible for testing.
     */
    private static class TestableEnumClassFactory extends EnumClassFactory {
        @Override
        public String getEnumName(JsonObject jObj) {
            return super.getEnumName(jObj);
        }
    }

    @Test
    public void testGetEnumName() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();

        // Case 1: JsonObject contains "Enum.name"
        JsonObject withEnumName = new JsonObject();
        withEnumName.put("Enum.name", "FIRST_VALUE");
        withEnumName.put("name", "SHOULD_BE_IGNORED");
        String result = factory.getEnumName(withEnumName);
        assertEquals("FIRST_VALUE", result);

        // Case 2: JsonObject contains only "name"
        JsonObject withNameOnly = new JsonObject();
        withNameOnly.put("name", "SECOND_VALUE");
        result = factory.getEnumName(withNameOnly);
        assertEquals("SECOND_VALUE", result);

        // Case 3: JsonObject contains neither key
        JsonObject empty = new JsonObject();
        result = factory.getEnumName(empty);
        assertNull(result);
    }
}
