package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#writeEnumAsJsonObject(boolean)}.
 */
public class WriteOptionsBuilder_writeEnumAsJsonObject_31_SBTest {

    @Test
    public void testWriteEnumAsJsonObject() throws Exception {
        // ----- case: writePublicFieldsOnly = true -----
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.writeEnumAsJsonObject(true);

        Object optionsTrue = getPrivateField(builderTrue, "options");
        boolean enumPublicFieldsOnlyTrue = (boolean) getPrivateField(optionsTrue, "enumPublicFieldsOnly");
        Object enumWriterTrue = getPrivateField(optionsTrue, "enumWriter");

        assertTrue("enumPublicFieldsOnly should be true when writeEnumAsJsonObject(true) is called",
                enumPublicFieldsOnlyTrue);
        assertSame("enumWriter should be DefaultWriteOptions.nullWriter",
                DefaultWriteOptions.nullWriter, enumWriterTrue);

        // ----- case: writePublicFieldsOnly = false -----
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.writeEnumAsJsonObject(false);

        Object optionsFalse = getPrivateField(builderFalse, "options");
        boolean enumPublicFieldsOnlyFalse = (boolean) getPrivateField(optionsFalse, "enumPublicFieldsOnly");
        Object enumWriterFalse = getPrivateField(optionsFalse, "enumWriter");

        assertFalse("enumPublicFieldsOnly should be false when writeEnumAsJsonObject(false) is called",
                enumPublicFieldsOnlyFalse);
        assertSame("enumWriter should still be DefaultWriteOptions.nullWriter",
                DefaultWriteOptions.nullWriter, enumWriterFalse);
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
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
