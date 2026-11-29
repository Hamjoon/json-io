package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setTrueCharacter_43_SDTest {

    @Test
    public void testSetTrueCharacter() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character trueChar = 'Y';

        // Act
        ReadOptionsBuilder returned = builder.setTrueCharacter(trueChar);
        ReadOptions options = builder.build();

        // Assert – the builder should be returned for chaining
        assertSame("setTrueCharacter should return the same builder instance", builder, returned);

        // Assert – the true character should be stored in the built ReadOptions
        // ReadOptions exposes the configured true character via getTrueChar()
        assertEquals("The true character was not set correctly", trueChar, options.getTrueChar());
    }
}
