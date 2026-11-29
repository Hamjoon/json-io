package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#setFalseCharacter(Character)}.
 */
public class ReadOptionsBuilder_setFalseCharacter_44_STest {

    @Test
    public void testSetFalseCharacter() throws Exception {
        // Arrange: create a builder and a test character
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character testChar = 'Z';

        // Act: set the false character and build the options object
        builder.setFalseCharacter(testChar);
        Object readOptions = builder.build();   // concrete type is ReadOptions

        // Assert: the built ReadOptions instance contains the character we set.
        // The exact field name is an internal implementation detail, so we locate it
        // by scanning all fields of type char/Character and checking the value.
        boolean found = false;
        for (Field field : readOptions.getClass().getDeclaredFields()) {
            Class<?> type = field.getType();
            if (type == char.class || type == Character.class) {
                field.setAccessible(true);
                Object value = field.get(readOptions);
                // value may be a Character (boxed) or a primitive char (auto‑boxed)
                if (testChar.equals(value)) {
                    found = true;
                    break;
                }
            }
        }

        assertTrue("ReadOptions should contain the false character set via the builder", found);
    }
}
