package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setFalseCharacter_44_SBTest {

    @Test
    public void testSetFalseCharacter() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expected = 'X';

        // Act
        builder.setFalseCharacter(expected);
        ReadOptions options = builder.build();

        // Use reflection to reach the private fields that store the false character
        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        Field falseCharField = converterOptions.getClass().getDeclaredField("falseChar");
        falseCharField.setAccessible(true);
        Object actual = falseCharField.get(converterOptions);

        // Assert
        assertEquals("The false character should be set to the value supplied to the builder",
                expected, actual);
    }
}
