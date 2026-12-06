package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setFalseCharacter_44_SDTest {

    @Test
    public void testSetFalseCharacter() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expected = 'Z';

        // Act – set a non‑null character
        builder.setFalseCharacter(expected);

        // Assert – the private field that stores the value must contain the character we set
        Field falseCharField = ReadOptionsBuilder.class.getDeclaredField("falseChar");
        falseCharField.setAccessible(true);
        assertEquals("The false character should be stored correctly", expected, falseCharField.get(builder));

        // Act – set a null character (clears the value)
        builder.setFalseCharacter(null);

        // Assert – the field must now be null
        assertNull("The false character should be cleared to null", falseCharField.get(builder));
    }
}
