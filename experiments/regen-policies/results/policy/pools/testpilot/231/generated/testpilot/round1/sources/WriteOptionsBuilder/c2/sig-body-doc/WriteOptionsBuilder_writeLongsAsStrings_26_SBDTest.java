package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_26_SBDTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // ----- true case ----------------------------------------------------
        WriteOptionsBuilder builderTrue = WriteOptionsBuilder.builder();
        builderTrue.writeLongsAsStrings(true);
        Object optionsTrue = builderTrue.build();               // returns WriteOptions
        boolean flagTrue = (boolean) getPrivateField(optionsTrue, "writeLongsAsStrings");
        assertTrue("writeLongsAsStrings should be true when set to true", flagTrue);

        // ----- false case ---------------------------------------------------
        WriteOptionsBuilder builderFalse = WriteOptionsBuilder.builder();
        builderFalse.writeLongsAsStrings(false);
        Object optionsFalse = builderFalse.build();             // returns WriteOptions
        boolean flagFalse = (boolean) getPrivateField(optionsFalse, "writeLongsAsStrings");
        assertFalse("writeLongsAsStrings should be false when set to false", flagFalse);
    }

    /**
     * Utility to read a private (or package‑private) field via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
