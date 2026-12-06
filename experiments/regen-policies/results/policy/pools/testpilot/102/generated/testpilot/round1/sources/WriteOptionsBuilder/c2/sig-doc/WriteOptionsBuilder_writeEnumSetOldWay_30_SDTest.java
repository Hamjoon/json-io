package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#writeEnumSetOldWay(boolean)}.
 */
public class WriteOptionsBuilder_writeEnumSetOldWay_30_SDTest {

    @Test
    public void testWriteEnumSetOldWay() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // set to true and verify internal flag
        builder.writeEnumSetOldWay(true);
        boolean flagTrue = (Boolean) getPrivateField(builder, "writeEnumSetOldWay");
        assertTrue("writeEnumSetOldWay should be true after setting true", flagTrue);

        // set to false and verify internal flag
        builder.writeEnumSetOldWay(false);
        boolean flagFalse = (Boolean) getPrivateField(builder, "writeEnumSetOldWay");
        assertFalse("writeEnumSetOldWay should be false after setting false", flagFalse);
    }

    /**
     * Utility to read a private field via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
