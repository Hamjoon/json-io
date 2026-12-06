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
        Character expected = 'X';

        // Act: set the false character and build the options object
        builder.setFalseCharacter(expected);
        Object readOptions = builder.build();   // the concrete type is ReadOptions

        // Assert: the internal field that stores the false character must contain the expected value.
        // The field name in ReadOptions is "falseChar" (as of json‑io 4.x). If the name changes,
        // we fall back to "falseCharacter" to keep the test robust.
        Field field;
        try {
            field = readOptions.getClass().getDeclaredField("falseChar");
        } catch (NoSuchFieldException e) {
            field = readOptions.getClass().getDeclaredField("falseCharacter");
        }
        field.setAccessible(true);
        Character actual = (Character) field.get(readOptions);
        assertEquals("The false character should be set to the value supplied to the builder",
                     expected, actual);
    }
}
