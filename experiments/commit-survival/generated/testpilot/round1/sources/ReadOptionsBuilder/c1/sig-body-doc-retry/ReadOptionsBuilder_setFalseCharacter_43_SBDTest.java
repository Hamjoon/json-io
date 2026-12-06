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

    /**
     * Retrieves the {@code falseChar} field value from the {@code ConverterOptions}
     * contained within a {@code ReadOptions} instance via reflection.
     *
     * @param options the {@code ReadOptions} instance
     * @return the stored {@code Character} value (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static Character getFalseCharViaReflection(ReadOptions options) throws Exception {
        // Access the private 'converterOptions' field inside ReadOptions
        Field convField = ReadOptions.class.getDeclaredField("converterOptions");
        convField.setAccessible(true);
        Object convObj = convField.get(options);

        // Access the private 'falseChar' field inside the ConverterOptions implementation
        Field falseCharField = convObj.getClass().getDeclaredField("falseChar");
        falseCharField.setAccessible(true);
        return (Character) falseCharField.get(convObj);
    }

    @Test
    public void testSetFalseCharacter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that a non‑null character is stored correctly
        // -----------------------------------------------------------------
        Character expected = 'F';
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.setFalseCharacter(expected);
        ReadOptions options = builder.build();

        Character actual = getFalseCharViaReflection(options);
        assertEquals("The false character should be stored as the value supplied.", expected, actual);

        // -----------------------------------------------------------------
        // 2. Verify that a null character clears the setting
        // -----------------------------------------------------------------
        builder = new ReadOptionsBuilder();
        builder.setFalseCharacter(null);
        options = builder.build();

        actual = getFalseCharViaReflection(options);
        assertNull("A null false character should result in a null stored value.", actual);
    }
}
