package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setTrueCharacter_42_STest {

    @Test
    public void testSetTrueCharacter() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character customTrueChar = 'Y';

        // Act
        builder.setTrueCharacter(customTrueChar);
        ReadOptions options = builder.build();

        // Assert – try the most recent public accessor first,
        // then fall back to older accessor names, then finally to a field.
        Character actual = null;

        // 1. Newer versions expose getTrueCharacter()
        try {
            Method m = ReadOptions.class.getMethod("getTrueCharacter");
            Object result = m.invoke(options);
            actual = (result instanceof Character) ? (Character) result
                                                    : (result instanceof Character) ? (Character) result
                                                    : (result instanceof Number) ? (char) ((Number) result).intValue()
                                                    : null;
        } catch (NoSuchMethodException ignored) {
        }

        // 2. Older versions expose getTrueChar()
        if (actual == null) {
            try {
                Method m = ReadOptions.class.getMethod("getTrueChar");
                Object result = m.invoke(options);
                if (result instanceof Character) {
                    actual = (Character) result;
                } else if (result instanceof Number) { // primitive char is boxed as Integer
                    actual = (char) ((Number) result).intValue();
                }
            } catch (NoSuchMethodException ignored) {
            }
        }

        // 3. Direct field access – try possible field names
        if (actual == null) {
            String[] possibleFieldNames = {"trueChar", "trueCharacter", "trueCharValue"};
            Field field = null;
            for (String name : possibleFieldNames) {
                try {
                    field = ReadOptions.class.getDeclaredField(name);
                    field.setAccessible(true);
                    break;
                } catch (NoSuchFieldException ignored) {
                }
            }
            if (field == null) {
                fail("Unable to locate a true‑character accessor in ReadOptions");
            } else {
                Object value = field.get(options);
                if (value instanceof Character) {
                    actual = (Character) value;
                } else if (value instanceof Number) { // primitive char stored as int
                    actual = (char) ((Number) value).intValue();
                } else {
                    fail("True‑character field is of unexpected type: " + value);
                }
            }
        }

        assertEquals("The true character should be the one set via the builder",
                     customTrueChar, actual);
    }
}
