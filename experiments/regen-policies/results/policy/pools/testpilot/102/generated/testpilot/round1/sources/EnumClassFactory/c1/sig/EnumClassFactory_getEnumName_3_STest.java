package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class EnumClassFactory_getEnumName_3_STest {

    @Test
    public void testGetEnumName() {
        // Arrange – a concrete instance of the factory (the class is not abstract)
        EnumClassFactory factory = new EnumClassFactory();

        // 1. Direct “name” field
        JsonObject withName = new JsonObject();
        withName.put("name", "FIRST_VALUE");
        String nameResult = factory.getEnumName(withName);
        assertEquals("FIRST_VALUE", nameResult);

        // 2. Fallback to “$enum” field with fully‑qualified enum name
        JsonObject withEnum = new JsonObject();
        withEnum.put("$enum", "com.example.MyEnum:SECOND_VALUE");
        String enumResult = factory.getEnumName(withEnum);
        assertEquals("SECOND_VALUE", enumResult);

        // 3. No recognizable enum information – should throw JsonIoException
        JsonObject empty = new JsonObject();
        try {
            factory.getEnumName(empty);
            fail("Expected JsonIoException to be thrown when enum name cannot be resolved");
        } catch (JsonIoException e) {
            // Expected path – verify the message contains something useful
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("enum"));
        }
    }
}
