package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnumClassFactory_getEnumName_3_STest {

    @Test
    public void testGetEnumName() {
        // Arrange – a JsonObject that contains the enum constant name under the key
        // that EnumClassFactory actually looks for (\"$enum\").
        JsonObject withValue = new JsonObject();
        withValue.put("$enum", "RED");

        // Act – invoke the protected method (accessible because the test is in the same package)
        EnumClassFactory factory = new EnumClassFactory();
        String enumName = factory.getEnumName(withValue);

        // Assert – the method should return the exact string stored under \"$enum\"
        assertEquals("RED", enumName);

        // Arrange – a JsonObject that does NOT contain the \"$enum\" key
        JsonObject withoutValue = new JsonObject();

        // Act – invoke the method again
        String missingEnumName = factory.getEnumName(withoutValue);

        // Assert – the method should return null when the key is absent
        assertNull(missingEnumName);
    }
}
