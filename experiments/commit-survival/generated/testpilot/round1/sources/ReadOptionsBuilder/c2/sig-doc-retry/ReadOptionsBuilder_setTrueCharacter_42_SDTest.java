package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setTrueCharacter_42_SDTest {

    @Test
    public void testSetTrueCharacter() {
        // Arrange: create a fresh builder and a distinct character to use for "true"
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character trueChar = 'Y';

        // Act: set the true character and capture the returned builder for chaining verification
        ReadOptionsBuilder returnedBuilder = builder.setTrueCharacter(trueChar);

        // Assert: the builder should return itself to allow method chaining
        assertSame("setTrueCharacter should return the same builder instance for chaining", builder, returnedBuilder);

        // Build the ReadOptions and verify that the true character was stored correctly
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);
        // The correct accessor in ReadOptions is getTrueChar()
        assertEquals("The true character should be the one that was set", trueChar, options.getTrueChar());
    }
}
