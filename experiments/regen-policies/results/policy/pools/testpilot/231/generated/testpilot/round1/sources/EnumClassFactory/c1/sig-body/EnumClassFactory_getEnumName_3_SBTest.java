package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnumClassFactory_getEnumName_3_SBTest {

    // Subclass to expose the protected getEnumName method
    private static class TestEnumClassFactory extends EnumClassFactory {
        public String exposeGetEnumName(JsonObject jObj) {
            return super.getEnumName(jObj);
        }
    }

    @Test
    public void testGetEnumName() {
        TestEnumClassFactory factory = new TestEnumClassFactory();

        // Case 1: JsonObject contains "Enum.name"
        JsonObject objWithEnumName = new JsonObject();
        objWithEnumName.put("Enum.name", "FIRST_VALUE");
        objWithEnumName.put("name", "SHOULD_BE_IGNORED");
        String result1 = factory.exposeGetEnumName(objWithEnumName);
        assertEquals("FIRST_VALUE", result1);

        // Case 2: JsonObject does NOT contain "Enum.name" but contains "name"
        JsonObject objWithNameOnly = new JsonObject();
        objWithNameOnly.put("name", "SECOND_VALUE");
        String result2 = factory.exposeGetEnumName(objWithNameOnly);
        assertEquals("SECOND_VALUE", result2);
    }
}
