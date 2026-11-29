package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class ReadOptionsBuilder_setTrueCharacter_43_SBTest {

    @Test
    public void testSetTrueCharacter() {
        // Create a builder and set a non‑null true character
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expected = 'Y';
        builder.setTrueCharacter(expected);

        // Reach into the builder to obtain the internal ReadOptions instance
        Object readOptions = getPrivateField(builder, "options");
        // From the ReadOptions obtain the ConverterOptions instance
        Object converterOptions = getPrivateField(readOptions, "converterOptions");
        // Finally read the trueChar field
        Character actual = (Character) getPrivateField(converterOptions, "trueChar");

        assertEquals("The true character should be set to the supplied value", expected, actual);

        // Now set the true character to null and verify the field is cleared
        builder.setTrueCharacter(null);
        readOptions = getPrivateField(builder, "options");
        converterOptions = getPrivateField(readOptions, "converterOptions");
        actual = (Character) getPrivateField(converterOptions, "trueChar");

        assertNull("The true character should be null after setting null", actual);
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target the object containing the field
     * @param name   the name of the field
     * @return the value of the field
     */
    private static Object getPrivateField(Object target, String name) {
        try {
            Field field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(target);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access field '" + name + "' on " + target, e);
        }
    }
}
