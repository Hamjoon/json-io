package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnumClassFactory_getEnumName_3_SBTest {

    // Subclass to expose the protected getEnumName method
    private static class TestEnumClassFactory extends EnumClassFactory {
        String callGetEnumName(JsonObject jObj) {
            return getEnumName(jObj);
        }
    }

    @Test
    public void testGetEnumName() {
        TestEnumClassFactory factory = new TestEnumClassFactory();

        // Case 1: both "Enum.name" and "name" present – should prefer "Enum.name"
        JsonObject both = new JsonObject();
        both.put("Enum.name", "PRIMARY");
        both.put("name", "SECONDARY");
        assertEquals("PRIMARY", factory.callGetEnumName(both));

        // Case 2: only "name" present – should return that value
        JsonObject onlyName = new JsonObject();
        onlyName.put("name", "ONLY_NAME");
        assertEquals("ONLY_NAME", factory.callGetEnumName(onlyName));

        // Case 3: neither key present – should return null
        JsonObject empty = new JsonObject();
        assertNull(factory.callGetEnumName(empty));
    }
}
