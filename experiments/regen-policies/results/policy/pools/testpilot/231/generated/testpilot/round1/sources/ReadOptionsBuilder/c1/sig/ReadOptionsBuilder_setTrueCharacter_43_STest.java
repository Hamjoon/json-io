package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setTrueCharacter_43_STest {

    @Test
    public void testSetTrueCharacter() throws Exception {
        // Arrange: create a builder and define a custom true character
        Character expected = 'Y';
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the true character and build the ReadOptions instance
        ReadOptions options = builder.setTrueCharacter(expected).build();

        // Assert: the internal true‑character field of ReadOptions matches the value we set.
        // The field name in the library is "trueChar". If the implementation changes,
        // we fall back to a field named "trueCharacter".
        Field trueCharField;
        try {
            trueCharField = options.getClass().getDeclaredField("trueChar");
        } catch (NoSuchFieldException e) {
            trueCharField = options.getClass().getDeclaredField("trueCharacter");
        }
        trueCharField.setAccessible(true);
        Object actual = trueCharField.get(options);

        assertEquals("The true character should be the one set via the builder", expected, actual);
    }
}
