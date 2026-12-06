package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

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
        try {
            Field field = options.getClass().getDeclaredField("trueChar");
            field.setAccessible(true);
            Object value = field.get(options);
            assertEquals("The true character was not set correctly", trueChar, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to verify trueChar via reflection: " + e);
        }
    }
}
