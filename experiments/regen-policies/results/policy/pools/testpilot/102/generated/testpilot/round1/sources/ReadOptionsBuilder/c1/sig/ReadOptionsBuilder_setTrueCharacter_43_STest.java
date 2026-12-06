package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setTrueCharacter_43_STest {

    @Test
    public void testSetTrueCharacter() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expected = 'Y';

        // Act
        builder.setTrueCharacter(expected);
        Object readOptions = builder.build(); // the concrete type is ReadOptions

        // Assert – first try the public getter, otherwise fall back to field access
        try {
            java.lang.reflect.Method getter = readOptions.getClass().getMethod("getTrueChar");
            Object actual = getter.invoke(readOptions);
            assertEquals("The true character should be set via the getter.", expected, actual);
        } catch (NoSuchMethodException e) {
            java.lang.reflect.Field field = readOptions.getClass().getDeclaredField("trueChar");
            field.setAccessible(true);
            Object actual = field.get(readOptions);
            assertEquals("The true character should be set via the field.", expected, actual);
        }
    }
}
