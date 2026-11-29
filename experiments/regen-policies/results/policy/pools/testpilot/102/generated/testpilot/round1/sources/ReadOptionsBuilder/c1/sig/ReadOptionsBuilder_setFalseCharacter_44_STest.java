package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setFalseCharacter_44_STest {

    @Test
    public void testSetFalseCharacter() throws Exception {
        // Arrange: create a builder and a distinct character value
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expected = '✖';   // an uncommon character to avoid accidental defaults

        // Act: set the false character
        ReadOptionsBuilder returned = builder.setFalseCharacter(expected);

        // Assert 1: the builder returns itself for fluent chaining
        assertSame("setFalseCharacter should return the same builder instance", builder, returned);

        // Assert 2: the private field that stores the false character is correctly updated
        Field falseCharField = ReadOptionsBuilder.class.getDeclaredField("falseChar");
        falseCharField.setAccessible(true);
        Object actual = falseCharField.get(builder);
        assertEquals("The false character field should contain the value supplied to setFalseCharacter",
                     expected, actual);
    }
}
