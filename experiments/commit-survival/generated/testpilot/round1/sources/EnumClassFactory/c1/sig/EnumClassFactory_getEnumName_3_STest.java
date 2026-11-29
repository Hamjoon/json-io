package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnumClassFactory_getEnumName_3_STest {

    @Test
    public void testGetEnumName() {
        // Arrange – a JsonObject that contains the "$enum" entry
        JsonObject withEnum = new JsonObject();
        withEnum.put("$enum", "MY_VALUE");

        // Act – invoke the protected method (accessible because the test is in the same package)
        EnumClassFactory factory = new EnumClassFactory();
        String resultWithEnum = factory.getEnumName(withEnum);

        // Assert – the method should return the exact string stored under "$enum"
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
