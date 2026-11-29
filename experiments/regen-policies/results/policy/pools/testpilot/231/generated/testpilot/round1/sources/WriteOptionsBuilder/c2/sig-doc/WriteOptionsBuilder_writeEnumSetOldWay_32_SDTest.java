package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#writeEnumSetOldWay(boolean)}.
 */
public class WriteOptionsBuilder_writeEnumSetOldWay_32_SDTest {

    /**
     * Verifies that the {@code writeEnumSetOldWay} flag is stored correctly inside the builder.
     * The test uses reflection to read the private field that holds the option value.
     */
    @Test
    public void testWriteEnumSetOldWay() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // set the flag to true and verify
        builder.writeEnumSetOldWay(true);
        boolean storedTrue = (boolean) getPrivateField(builder, "writeEnumSetOldWay");
        assertTrue("writeEnumSetOldWay should be true after setting true", storedTrue);

        // set the flag to false and verify
        builder.writeEnumSetOldWay(false);
        boolean storedFalse = (boolean) getPrivateField(builder, "writeEnumSetOldWay");
        assertFalse("writeEnumSetOldWay should be false after setting false", storedFalse);
    }

    /**
     * Helper that extracts a private field value via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the private field
     * @return the value of the field
     * @throws Exception if the field cannot be accessed
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
