package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_writeEnumSetOldWay_32_STest {

    @Test
    public void testWriteEnumSetOldWay() throws Exception {
        // Build options with the flag set to true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.writeEnumSetOldWay(true).build();

        // Verify the internal flag is true
        Boolean flagTrue = (Boolean) getPrivateField(optionsTrue, "writeEnumSetOldWay");
        assertTrue("writeEnumSetOldWay should be true when set to true", flagTrue);

        // Build options with the flag set to false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.writeEnumSetOldWay(false).build();

        // Verify the internal flag is false
        Boolean flagFalse = (Boolean) getPrivateField(optionsFalse, "writeEnumSetOldWay");
        assertFalse("writeEnumSetOldWay should be false when set to false", flagFalse);
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
