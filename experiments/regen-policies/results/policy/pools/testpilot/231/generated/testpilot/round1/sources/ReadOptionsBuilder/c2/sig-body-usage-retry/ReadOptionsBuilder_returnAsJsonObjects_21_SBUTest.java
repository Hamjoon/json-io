package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SBUTest {

    @Test
    public void testReturnAsJsonObjects() throws Exception {
        // Build a ReadOptions instance with the returnAsJsonObjects flag enabled
        ReadOptions options = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        /*
         * The internal representation of the "return as JSON objects" flag has changed
         * across json‑io versions.  In newer releases the flag is stored in a boolean
         * field named `returnAsJsonObjects`.  In older releases it was stored in an
         * enum field named `returnType`.  The test therefore tries the newer field
         * first and falls back to the older one if necessary.
         */
        Object actualValue;
        try {
            // Newer versions – a boolean flag
            Field jsonFlag = ReadOptions.class.getDeclaredField("returnAsJsonObjects");
            jsonFlag.setAccessible(true);
            actualValue = jsonFlag.get(options);
            assertTrue("ReadOptions should be configured to return JSON objects (boolean flag)",
                    (Boolean) actualValue);
            return; // success – no need to check the enum field
        } catch (NoSuchFieldException ignored) {
            // Continue to the legacy check
        }

        // Legacy versions – an enum field called `returnType`
        Field returnTypeField = ReadOptions.class.getDeclaredField("returnType");
        returnTypeField.setAccessible(true);
        Object returnTypeValue = returnTypeField.get(options);

        // Expected enum constant is ReadOptions.ReturnType.JSON_OBJECTS
        Field jsonObjectsField = ReadOptions.ReturnType.class.getDeclaredField("JSON_OBJECTS");
        jsonObjectsField.setAccessible(true);
        Object expected = jsonObjectsField.get(null);

        assertEquals("ReadOptions should be configured to return JSON objects (enum field)",
                expected, returnTypeValue);
    }
}
