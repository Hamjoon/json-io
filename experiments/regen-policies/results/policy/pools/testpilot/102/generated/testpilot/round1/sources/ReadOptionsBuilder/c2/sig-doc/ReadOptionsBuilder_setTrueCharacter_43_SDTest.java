package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setTrueCharacter_43_SDTest {

    @Test
    public void testSetTrueCharacter() throws Exception {
        // Arrange – the character we want to use for representing true values
        Character expected = 'Y';

        // Act – configure the builder and build the ReadOptions instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.setTrueCharacter(expected);
        Object readOptions = builder.build();   // the concrete type is ReadOptions (package‑private)

        // Assert – the internal true‑character field reflects the value we set.
        // The field name in the current json‑io implementation is either "trueChar"
        // or "trueCharacter".  We try both to stay robust against minor version changes.
        Field field;
        try {
            field = readOptions.getClass().getDeclaredField("trueChar");
        } catch (NoSuchFieldException e) {
            field = readOptions.getClass().getDeclaredField("trueCharacter");
        }
        field.setAccessible(true);
        Character actual = (Character) field.get(readOptions);

        assertEquals("The true character should be the one supplied to the builder", expected, actual);
    }
}
