package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class EnumClassFactory_getEnumName_3_SBTest {

    @Test
    public void testGetEnumName() throws Exception {
        // Prepare a concrete instance of EnumClassFactory (it is not abstract in the library)
        EnumClassFactory factory = new EnumClassFactory();

        // Use reflection to access the protected method
        Method getEnumName = EnumClassFactory.class.getDeclaredMethod("getEnumName", JsonObject.class);
        getEnumName.setAccessible(true);

        // 1. JsonObject contains "Enum.name" – should return that value
        JsonObject objWithEnumName = new JsonObject();
        objWithEnumName.put("Enum.name", "FOO");
        objWithEnumName.put("name", "BAR"); // also present, but should be ignored
        String result1 = (String) getEnumName.invoke(factory, objWithEnumName);
        assertEquals("FOO", result1);

        // 2. JsonObject contains only "name" – should return that value
        JsonObject objWithNameOnly = new JsonObject();
        objWithNameOnly.put("name", "BAZ");
        String result2 = (String) getEnumName.invoke(factory, objWithNameOnly);
        assertEquals("BAZ", result2);

        // 3. JsonObject contains neither key – should return null
        JsonObject emptyObj = new JsonObject();
        String result3 = (String) getEnumName.invoke(factory, emptyObj);
        assertNull(result3);
    }
}
