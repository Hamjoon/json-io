package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setFalseCharacter_43_STest {

    @Test
    public void testSetFalseCharacter() throws Exception {
        // Arrange: create a builder and a test character
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character testChar = 'F';

        // Act: set the false character and build the options object
        builder.setFalseCharacter(testChar);
        ReadOptions readOptions = builder.build();   // build() returns a ReadOptions instance

        // Assert: the internal falseChar field of the built options matches the test character
        // In json‑io the field is named "falseChar" (not "falseCharacter").
        Field falseCharField = readOptions.getClass().getDeclaredField("falseChar");
        falseCharField.setAccessible(true);
        Character actualChar = (Character) falseCharField.get(readOptions);
        assertEquals("The false character should be set to the value provided to the builder",
                     testChar, actualChar);
    }
}
