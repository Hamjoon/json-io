package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class ReadOptionsBuilder_setTrueCharacter_42_SBTest {

    @Test
    public void testSetTrueCharacter() throws Exception {
        // Test with a non‑null character
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.setTrueCharacter('Y').build();

        // Access the private ConverterOptions inside ReadOptions
        Field convOptsField = ReadOptions.class.getDeclaredField("converterOptions");
        convOptsField.setAccessible(true);
        Object convOpts = convOptsField.get(options);

        // Access the trueChar field inside ConverterOptions
        Field trueCharField = convOpts.getClass().getDeclaredField("trueChar");
        trueCharField.setAccessible(true);
        Character trueChar = (Character) trueCharField.get(convOpts);

        assertEquals(Character.valueOf('Y'), trueChar);

        // Test with a null character (should store null)
        ReadOptions optionsNull = new ReadOptionsBuilder()
                .setTrueCharacter(null)
                .build();

        Object convOptsNull = convOptsField.get(optionsNull);
        Character trueCharNull = (Character) trueCharField.get(convOptsNull);
        assertNull(trueCharNull);
    }
}
