package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumSetOldWay_30_SDTest {

    @Test
    public void testWriteEnumSetOldWay() throws Exception {
        // Create a builder and enable the old‑way enum‑set handling
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.writeEnumSetOldWay(true);

        // Verify that the internal flag was set to true
        boolean flagTrue = readEnumSetOldWayFlag(builderTrue);
        assertTrue("writeEnumSetOldWay(true) should set the internal flag to true", flagTrue);

        // Create another builder and disable the old‑way enum‑set handling
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.writeEnumSetOldWay(false);

        // Verify that the internal flag was set to false
        boolean flagFalse = readEnumSetOldWayFlag(builderFalse);
        assertFalse("writeEnumSetOldWay(false) should set the internal flag to false", flagFalse);
    }

    /**
     * Uses reflection to obtain the private boolean field that stores the
     * enum‑set‑old‑way option inside WriteOptionsBuilder.
     *
     * @param builder the instance to inspect
     * @return the value of the flag
     * @throws Exception if the field cannot be accessed
     */
    private static boolean readEnumSetOldWayFlag(WriteOptionsBuilder builder) throws Exception {
        // The field name may differ between library versions; try the most likely candidates.
        String[] possibleNames = {"writeEnumSetOldWay", "enumSetOldWay", "enumSetOldWayFlag", "writeEnumSetOldWayFlag"};
        Field field = null;
        for (String name : possibleNames) {
            try {
                field = WriteOptionsBuilder.class.getDeclaredField(name);
                break;
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }
        if (field == null) {
            fail("Unable to locate the internal flag for writeEnumSetOldWay in WriteOptionsBuilder");
        }
        field.setAccessible(true);
        return field.getBoolean(builder);
    }
}
