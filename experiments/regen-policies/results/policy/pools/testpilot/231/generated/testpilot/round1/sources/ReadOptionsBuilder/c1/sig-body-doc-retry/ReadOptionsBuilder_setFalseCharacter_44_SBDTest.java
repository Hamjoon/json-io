package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#setFalseCharacter(Character)}.
 */
public class ReadOptionsBuilder_setFalseCharacter_44_SBDTest {

    @Test
    public void testSetFalseCharacter() throws Exception {
        // Arrange – create a builder and set a non‑null false character
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions optsWithChar = builder.setFalseCharacter('Z').build();

        // Assert – the internal ConverterOptions.falseChar must be the character we set
        Object converterOptions = getPrivateField(optsWithChar, "converterOptions");
        Character falseChar = (Character) getPrivateField(converterOptions, "falseChar");
        assertEquals(Character.valueOf('Z'), falseChar);

        // Arrange – create a fresh builder for the null case
        ReadOptionsBuilder builderNull = new ReadOptionsBuilder();
        ReadOptions optsWithNull = builderNull.setFalseCharacter(null).build();

        // Assert – the falseChar field should now be null
        Object converterOptionsNull = getPrivateField(optsWithNull, "converterOptions");
        Object falseCharNull = getPrivateField(converterOptionsNull, "falseChar");
        assertNull(falseCharNull);
    }

    /**
     * Utility method to read a private (or package‑private) field via reflection.
     *
     * @param target the object from which to read the field
     * @param name   the field name
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }
}
