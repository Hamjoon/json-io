package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class ReadOptionsBuilder_setTrueCharacter_42_SBDTest {

    @Test
    public void testSetTrueCharacter() throws Exception {
        // Arrange: the character we want to use for representing true values
        Character expected = 'Y';

        // Act: build a ReadOptions instance with the true character set
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.setTrueCharacter(expected);
        ReadOptions options = builder.build();

        // Assert: the internal ConverterOptions.trueChar field reflects the value we set
        // (accessed via reflection to avoid visibility issues)
        Field converterOptionsField = options.getClass()
                                             .getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        Field trueCharField = converterOptions.getClass()
                                              .getDeclaredField("trueChar");
        trueCharField.setAccessible(true);
        Character actual = (Character) trueCharField.get(converterOptions);

        assertEquals(expected, actual);
    }
}
