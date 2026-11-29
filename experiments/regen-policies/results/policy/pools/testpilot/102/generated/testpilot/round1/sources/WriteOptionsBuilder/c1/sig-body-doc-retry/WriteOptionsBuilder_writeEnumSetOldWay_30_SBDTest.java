package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumSetOldWay_30_SBDTest {

    @Test
    public void testWriteEnumSetOldWay() throws Exception {
        // 1. Verify the default value (should be true as per current implementation)
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertTrue("Default enumSetWrittenOldWay should be true",
                (boolean) getPrivateField(defaultOptions, "enumSetWrittenOldWay"));

        // 2. Set the flag to true and verify
        WriteOptions trueOptions = new WriteOptionsBuilder()
                .writeEnumSetOldWay(true)
                .build();
        assertTrue("enumSetWrittenOldWay should be true after calling writeEnumSetOldWay(true)",
                (boolean) getPrivateField(trueOptions, "enumSetWrittenOldWay"));

        // 3. Explicitly set the flag back to false and verify
        WriteOptions falseOptions = new WriteOptionsBuilder()
                .writeEnumSetOldWay(false)
                .build();
        assertFalse("enumSetWrittenOldWay should be false after calling writeEnumSetOldWay(false)",
                (boolean) getPrivateField(falseOptions, "enumSetWrittenOldWay"));
    }

    /**
     * Utility method to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
