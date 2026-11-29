package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setFalseCharacter_44_SBTest {

    @Test
    public void testSetFalseCharacter() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expected = 'F';

        // Act
        ReadOptionsBuilder returned = builder.setFalseCharacter(expected);
        ReadOptions options = builder.build();

        // Assert
        // The builder should be returned for fluent usage
        assertSame("setFalseCharacter should return the same builder instance", builder, returned);
        // The options object must not be null
        assertNotNull("ReadOptions should not be null after build()", options);
        // The converterOptions field must be present via its accessor
        assertNotNull("ConverterOptions should be initialized", options.getConverterOptions());
        // The false character must be set correctly
        assertEquals("False character should be set to the provided value",
                     expected,
                     options.getConverterOptions().falseChar);
    }
}
