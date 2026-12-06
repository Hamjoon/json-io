package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code prettyPrint(boolean)} method of {@link WriteOptionsBuilder}.
 */
public class WriteOptionsBuilder_prettyPrint_21_SBDTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // ---- prettyPrint set to true ----
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.prettyPrint(true);
        Object optionsTrue = builderTrue.build();               // returns a WriteOptions instance
        assertTrue("prettyPrint should be true when set to true",
                (Boolean) getFieldValue(optionsTrue, "prettyPrint"));

        // ---- prettyPrint set to false ----
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.prettyPrint(false);
        Object optionsFalse = builderFalse.build();
        assertFalse("prettyPrint should be false when set to false",
                (Boolean) getFieldValue(optionsFalse, "prettyPrint"));
    }

    /**
     * Utility that uses reflection to read a (possibly private) field value.
     *
     * @param target the object containing the field
     * @param name   the field name
     * @return the field value
     * @throws Exception if the field cannot be accessed
     */
    private static Object getFieldValue(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }
}
