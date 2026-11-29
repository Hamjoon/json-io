package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setTrueCharacter_43_SDTest {

    @Test
    public void testSetTrueCharacter() {
        // Arrange: create a builder and define a custom true character
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character customTrueChar = 'Y';

        // Act: set the true character and build the ReadOptions instance
        builder.setTrueCharacter(customTrueChar);
        ReadOptions options = builder.build();

        // Assert: the options should expose the same true character that was set
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("True character should be the one set via the builder",
                     customTrueChar.charValue(), options.getTrueChar());
    }
}
