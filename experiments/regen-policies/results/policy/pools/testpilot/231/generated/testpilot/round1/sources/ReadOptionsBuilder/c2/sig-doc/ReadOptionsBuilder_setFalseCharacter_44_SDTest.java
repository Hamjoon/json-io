package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setFalseCharacter_44_SDTest {

    @Test
    public void testSetFalseCharacter() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expected = 'X';

        // Act
        ReadOptionsBuilder returned = builder.setFalseCharacter(expected);
        // Verify that the builder is returned for fluent chaining
        assertSame("setFalseCharacter should return the same builder instance", builder, returned);

        // Build the ReadOptions to inspect the stored value
        ReadOptions options = builder.build();

        // Use reflection to read the private 'falseChar' field from ReadOptions
        Field falseCharField = ReadOptions.class.getDeclaredField("falseChar");
        falseCharField.setAccessible(true);
        Object actual = falseCharField.get(options);

        // Assert that the character we set is stored correctly
        assertEquals("The false character should be stored as the value supplied to setFalseCharacter",
                     expected, actual);
    }
}
