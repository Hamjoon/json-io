package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class EnumClassFactory_getEnumName_3_STest {

    @Test
    public void testGetEnumName() {
        // Arrange – a JsonObject that contains the "$enum" entry.
        // The "$enum" entry itself is a JsonObject that holds the actual enum name under the key "name".
        JsonObject enumValue = new JsonObject();
        enumValue.put("name", "MY_VALUE");

        JsonObject withEnum = new JsonObject();
        withEnum.put("$enum", enumValue);

        // Act – invoke the protected method (accessible because the test is in the same package)
        EnumClassFactory factory = new EnumClassFactory();
        String resultWithEnum = factory.getEnumName(withEnum);

        // Assert – the method should return the enum name stored under "$enum"."name"
        assertEquals("MY_VALUE", resultWithEnum);

        // Arrange – a JsonObject that does NOT contain the "$enum" entry
        JsonObject withoutEnum = new JsonObject();
        withoutEnum.put("someOtherKey", "irrelevant");

        // Act – invoke the method again
        String resultWithoutEnum = factory.getEnumName(withoutEnum);

        // Assert – the method should return null when the "$enum" key is missing
        assertNull(resultWithoutEnum);
    }
}
