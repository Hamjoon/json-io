package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class EnumClassFactory_getEnumName_3_SBTest {

    @Test
    public void testGetEnumName() {
        EnumClassFactory factory = new EnumClassFactory();

        // Case 1: JsonObject contains only "name"
        JsonObject onlyName = new JsonObject();
        onlyName.put("name", "SIMPLE_NAME");
        String resultOnlyName = factory.getEnumName(onlyName);
        assertEquals("When only 'name' is present, it should be returned", "SIMPLE_NAME", resultOnlyName);

        // Case 2: JsonObject contains only "Enum.name"
        JsonObject onlyEnumName = new JsonObject();
        onlyEnumName.put("Enum.name", "FULLY_QUALIFIED_NAME");
        String resultOnlyEnumName = factory.getEnumName(onlyEnumName);
        assertEquals("When only 'Enum.name' is present, it should be returned", "FULLY_QUALIFIED_NAME", resultOnlyEnumName);

        // Case 3: JsonObject contains both keys – "Enum.name" should win
        JsonObject both = new JsonObject();
        both.put("name", "SHOULD_BE_IGNORED");
        both.put("Enum.name", "PREFERRED_NAME");
        String resultBoth = factory.getEnumName(both);
        assertEquals("When both keys are present, 'Enum.name' should be returned", "PREFERRED_NAME", resultBoth);

        // Case 4: JsonObject contains neither key – should return null
        JsonObject none = new JsonObject();
        String resultNone = factory.getEnumName(none);
        assertNull("When neither key is present, the result should be null", resultNone);
    }
}
