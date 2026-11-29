package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.factory.EnumClassFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnumClassFactory_getEnumName_3_STest {

    @Test
    public void testGetEnumName() {
        // Arrange: create a JsonObject that mimics the structure used by EnumClassFactory
        JsonObject jsonObject = new JsonObject();
        // The "$enum" entry is a fully‑qualified enum class name followed by a colon and the enum constant name
        jsonObject.put("$enum", "com.example.TestEnum:MY_VALUE");

        // Act: invoke the protected getEnumName method (accessible because the test is in the same package)
        EnumClassFactory factory = new EnumClassFactory();
        String enumName = factory.getEnumName(jsonObject);

        // Assert: the method should return only the enum constant name part
        assertEquals("MY_VALUE", enumName);
    }
}
