package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class ReadOptionsBuilder_setTrueCharacter_43_STest {

    @Test
    public void testSetTrueCharacter() throws Exception {
        // Arrange – create a builder and define the character we expect to be stored
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        char expected = 'Y';

        // Act – set the true‑character and build the options object
        builder.setTrueCharacter(expected);
        Object readOptions = builder.build();   // the concrete type is ReadOptions

        // Assert – use reflection to read the private field that stores the true character.
        // The field name in the library may be either "trueCharacter" or "trueChar".
        Field trueCharField;
        try {
            trueCharField = readOptions.getClass().getDeclaredField("trueCharacter");
        } catch (NoSuchFieldException e) {
            trueCharField = readOptions.getClass().getDeclaredField("trueChar");
        }
        trueCharField.setAccessible(true);
        char actual = (Character) trueCharField.get(readOptions);

        assertEquals("The true character should be stored exactly as set via the builder",
                     expected, actual);
    }
}
