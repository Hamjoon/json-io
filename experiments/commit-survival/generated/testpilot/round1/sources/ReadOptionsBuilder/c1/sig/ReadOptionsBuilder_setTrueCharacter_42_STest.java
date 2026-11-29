package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setTrueCharacter_42_STest {

    @Test
    public void testSetTrueCharacter() throws Exception {
        // Arrange: create a builder and define a custom true character
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character customTrueChar = 'Y';

        // Act: set the true character and build the ReadOptions instance
        builder.setTrueCharacter(customTrueChar);
        ReadOptions options = builder.build();

        // Assert: the true character stored in the resulting ReadOptions matches the one we set.
        // Prefer a public accessor if it exists; otherwise fall back to reflection.
        Character actual;
        try {
            // The library provides a getter in newer versions.
            actual = (Character) ReadOptions.class.getMethod("getTrueCharacter").invoke(options);
        } catch (NoSuchMethodException e) {
            // Fallback to direct field access for older versions.
            Field trueCharField = ReadOptions.class.getDeclaredField("trueChar");
            trueCharField.setAccessible(true);
            actual = (Character) trueCharField.get(options);
        }

        assertEquals("The true character should be the one set via the builder", customTrueChar, actual);
    }
}
