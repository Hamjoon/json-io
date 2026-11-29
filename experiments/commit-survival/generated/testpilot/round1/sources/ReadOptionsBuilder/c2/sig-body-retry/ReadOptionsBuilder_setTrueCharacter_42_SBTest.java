package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setTrueCharacter_42_SBTest {

    /**
     * Retrieves the internal {@code ConverterOptions} instance from a {@code ReadOptions} object.
     * The library does not expose this field directly, and its name may change between versions.
     * This helper first tries a public/protected getter named {@code getConverterOptions},
     * and if that fails it falls back to scanning declared fields for a type whose simple name
     * ends with {@code "ConverterOptions"}.
     *
     * @param readOptions the {@code ReadOptions} instance
     * @return the internal {@code ConverterOptions} object
     * @throws Exception if the internal object cannot be located
     */
    private static Object getConverterOptions(ReadOptions readOptions) throws Exception {
        // 1. Try a conventional getter
        try {
            Method getter = ReadOptions.class.getDeclaredMethod("getConverterOptions");
            getter.setAccessible(true);
            return getter.invoke(readOptions);
        } catch (NoSuchMethodException ignored) {
            // continue to field‑search fallback
        }

        // 2. Scan declared fields for a type that looks like ConverterOptions
        for (Field f : ReadOptions.class.getDeclaredFields()) {
            if (f.getType().getSimpleName().endsWith("ConverterOptions")) {
                f.setAccessible(true);
                return f.get(readOptions);
            }
        }

        throw new NoSuchFieldException("Unable to locate ConverterOptions inside ReadOptions");
    }

    @Test
    public void testSetTrueCharacter() throws Exception {
        // -------------------------------------------------
        // 1) Verify that a non‑null character is stored correctly
        // -------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.setTrueCharacter('Y').build();

        Object convOpts = getConverterOptions(options);
        assertNotNull("ConverterOptions should not be null", convOpts);

        // Access the private trueChar field inside ConverterOptions
        Field trueCharField = convOpts.getClass().getDeclaredField("trueChar");
        trueCharField.setAccessible(true);
        Character trueChar = (Character) trueCharField.get(convOpts);

        assertEquals("The trueChar should be 'Y'", Character.valueOf('Y'), trueChar);

        // -------------------------------------------------
        // 2) Verify that a null character is stored as null
        // -------------------------------------------------
        ReadOptions optionsNull = new ReadOptionsBuilder()
                .setTrueCharacter(null)
                .build();

        Object convOptsNull = getConverterOptions(optionsNull);
        assertNotNull("ConverterOptions should not be null for null case", convOptsNull);

        Character trueCharNull = (Character) trueCharField.get(convOptsNull);
        assertNull("The trueChar should be null when setTrueCharacter(null) is used", trueCharNull);
    }
}
