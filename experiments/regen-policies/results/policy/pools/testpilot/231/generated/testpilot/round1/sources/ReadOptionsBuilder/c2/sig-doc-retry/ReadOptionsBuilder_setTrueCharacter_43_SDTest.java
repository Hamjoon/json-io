package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import com.cedarsoftware.io.ReadOptions;

/**
 * Tests for {@link ReadOptionsBuilder#setTrueCharacter(Character)}.
 */
public class ReadOptionsBuilder_setTrueCharacter_43_SDTest {

    @Test
    public void testSetTrueCharacter() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expected = 'X';

        // Act
        ReadOptionsBuilder returned = builder.setTrueCharacter(expected);

        // Verify fluent API returns the same builder instance
        assertSame("setTrueCharacter should return the same builder for chaining", builder, returned);

        // Build the ReadOptions instance
        ReadOptions readOptions = builder.build();

        // Use the public accessor (if available) to obtain the true‑character.
        // The ReadOptions class provides a getter for this value.
        Character actual = readOptions.getTrueCharacter();

        // Assert that the true‑character was set correctly.
        assertEquals("The true character should match the value set via the builder", expected, actual);
    }
}
