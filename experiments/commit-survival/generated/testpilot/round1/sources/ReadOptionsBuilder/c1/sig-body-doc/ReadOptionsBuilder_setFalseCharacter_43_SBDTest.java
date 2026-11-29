package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#setFalseCharacter(Character)}.
 */
public class ReadOptionsBuilder_setFalseCharacter_43_SBDTest {

    @Test
    public void testSetFalseCharacter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that a non‑null character is stored correctly
        // -----------------------------------------------------------------
        Character expected = 'F';
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.setFalseCharacter(expected);
        ReadOptions options = builder.build();

        // Try the public API first
        Character actual;
        try {
            actual = options.getConverterOptions().getFalseChar();
        } catch (Throwable t) {
            // Fall back to reflection if the getter does not exist
            Field convField = ReadOptions.class.getDeclaredField("converterOptions");
            convField.setAccessible(true);
            Object convObj = convField.get(options);
            Field falseCharField = convObj.getClass().getDeclaredField("falseChar");
            falseCharField.setAccessible(true);
            actual = (Character) falseCharField.get(convObj);
        }
        assertEquals("The false character should be stored as the value supplied.", expected, actual);

        // -----------------------------------------------------------------
        // 2. Verify that a null character clears the setting
        // -----------------------------------------------------------------
        builder = new ReadOptionsBuilder();
        builder.setFalseCharacter(null);
        options = builder.build();

        try {
            actual = options.getConverterOptions().getFalseChar();
        } catch (Throwable t) {
            Field convField = ReadOptions.class.getDeclaredField("converterOptions");
            convField.setAccessible(true);
            Object convObj = convField.get(options);
            Field falseCharField = convObj.getClass().getDeclaredField("falseChar");
            falseCharField.setAccessible(true);
            actual = (Character) falseCharField.get(convObj);
        }
        assertNull("A null false character should result in a null stored value.", actual);
    }
}
