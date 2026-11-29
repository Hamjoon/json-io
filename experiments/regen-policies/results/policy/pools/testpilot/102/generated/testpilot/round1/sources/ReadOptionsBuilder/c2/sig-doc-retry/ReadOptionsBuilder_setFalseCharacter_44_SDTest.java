package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setFalseCharacter_44_SDTest {

    @Test
    public void testSetFalseCharacter() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expected = 'Z';

        // Act – set a non‑null character
        builder.setFalseCharacter(expected);

        // Find the (single) Character field that stores the false character.
        // The exact field name may change between library versions, so we locate it by type.
        Field falseCharField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (f.getType() == Character.class) {
                f.setAccessible(true);
                falseCharField = f;
                break;
            }
        }
        assertNotNull("ReadOptionsBuilder should contain a Character field for the false character", falseCharField);

        // Assert – the field must contain the character we set
        assertEquals("The false character should be stored correctly", expected, falseCharField.get(builder));

        // Act – set a null character (clears the value)
        builder.setFalseCharacter(null);

        // Assert – the field must now be null
        assertNull("The false character should be cleared to null", falseCharField.get(builder));
    }
}
