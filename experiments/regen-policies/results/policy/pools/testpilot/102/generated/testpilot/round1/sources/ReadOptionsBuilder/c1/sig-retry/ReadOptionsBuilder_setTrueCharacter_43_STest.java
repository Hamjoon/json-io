package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setTrueCharacter_43_STest {

    @Test
    public void testSetTrueCharacter() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expected = 'Y';

        // Act
        builder.setTrueCharacter(expected);
        Object readOptions = builder.build(); // concrete type is ReadOptions

        // Assert – try the public getter(s), otherwise fall back to field access
        Object actual = null;
        boolean retrieved = false;

        // 1. try public getter getTrueChar()
        try {
            Method getter = readOptions.getClass().getMethod("getTrueChar");
            actual = getter.invoke(readOptions);
            retrieved = true;
        } catch (NoSuchMethodException ignored) {
        }

        // 2. try public getter getTrueCharacter()
        if (!retrieved) {
            try {
                Method getter = readOptions.getClass().getMethod("getTrueCharacter");
                actual = getter.invoke(readOptions);
                retrieved = true;
            } catch (NoSuchMethodException ignored) {
            }
        }

        // 3. try field trueChar
        if (!retrieved) {
            try {
                Field field = readOptions.getClass().getDeclaredField("trueChar");
                field.setAccessible(true);
                actual = field.get(readOptions);
                retrieved = true;
            } catch (NoSuchFieldException ignored) {
            }
        }

        // 4. try field trueCharacter
        if (!retrieved) {
            try {
                Field field = readOptions.getClass().getDeclaredField("trueCharacter");
                field.setAccessible(true);
                actual = field.get(readOptions);
                retrieved = true;
            } catch (NoSuchFieldException ignored) {
            }
        }

        // 5. final assertion – we must have retrieved a value
        assertTrue("Unable to locate the true character value via getter or field.", retrieved);
        assertEquals("The true character should be set correctly.", expected, actual);
    }
}
