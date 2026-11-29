package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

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
        Object readOptions = builder.build();   // concrete type is an implementation of ReadOptions

        // Assert: obtain the false character via the public accessor (if present) or fallback to reflection.
        char actual;
        try {
            // Most recent versions expose a getter named getFalseChar()
            Method getter = readOptions.getClass().getMethod("getFalseChar");
            actual = (char) getter.invoke(readOptions);
        } catch (NoSuchMethodException e) {
            // Older versions may expose getFalseCharacter()
            Method getter = readOptions.getClass().getMethod("getFalseCharacter");
            actual = (char) getter.invoke(readOptions);
        }

        assertEquals("The false character should be set to the value supplied to the builder",
                     expected.charValue(), actual);
    }
}
