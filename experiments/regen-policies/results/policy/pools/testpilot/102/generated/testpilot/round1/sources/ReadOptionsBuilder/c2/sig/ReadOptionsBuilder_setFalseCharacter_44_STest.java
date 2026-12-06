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
        Object readOptions = builder.build();   // the concrete type is ReadOptions

        // Assert: the internal false‑character field holds the value we set.
        // The field name in ReadOptions is not part of the public API, so we use reflection.
        // json‑io historically names this field either "falseChar" or "falseCharacter".
        Field falseField;
        try {
            falseField = readOptions.getClass().getDeclaredField("falseChar");
        } catch (NoSuchFieldException e) {
            // fallback to the alternative name used in some versions
            falseField = readOptions.getClass().getDeclaredField("falseCharacter");
        }
        falseField.setAccessible(true);
        Object actual = falseField.get(readOptions);
        assertEquals("The false character should be the one supplied to the builder", testChar, actual);
    }
}
