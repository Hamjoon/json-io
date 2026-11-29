package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ReadOptionsBuilder#setFalseCharacter(Character)}.
 */
public class ReadOptionsBuilder_setFalseCharacter_44_SBDTest {

    @Test
    public void testSetFalseCharacter() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expected = 'X';

        // Act
        ReadOptionsBuilder returned = builder.setFalseCharacter(expected);
        ReadOptions options = builder.build();   // obtain the built options

        // Assert – the builder should be returned for chaining
        assertSame("setFalseCharacter should return the same builder instance", builder, returned);

        // Verify that the false character was stored correctly via the public API
        assertEquals("The false character should be stored correctly", expected, options.getFalseCharacter());
    }
}
