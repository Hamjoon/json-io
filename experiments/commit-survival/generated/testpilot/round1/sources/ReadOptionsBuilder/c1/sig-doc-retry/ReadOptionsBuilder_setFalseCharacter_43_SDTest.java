package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setFalseCharacter_43_SDTest {

    /**
     * Helper that extracts the false‑character value from a {@link ReadOptions}
     * instance using reflection.  The actual field name differs between
     * library versions (it may be {@code falseCharacter} or {@code falseChar}),
     * so we try both.
     */
    private static Character extractFalseCharacter(ReadOptions options) {
        Class<?> clazz = options.getClass();
        try {
            Field f = clazz.getDeclaredField("falseCharacter");
            f.setAccessible(true);
            return (Character) f.get(options);
        } catch (NoSuchFieldException ignored) {
            // try the alternative name used in older versions
            try {
                Field f = clazz.getDeclaredField("falseChar");
                f.setAccessible(true);
                return (Character) f.get(options);
            } catch (Exception e) {
                throw new RuntimeException("Unable to locate false character field in ReadOptions", e);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to read false character from ReadOptions", e);
        }
    }

    @Test
    public void testSetFalseCharacter() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify that the method returns the same builder instance (fluent API)
        ReadOptionsBuilder returned = builder.setFalseCharacter('X');
        assertSame("setFalseCharacter should return the same builder for chaining", builder, returned);

        // Build the options and verify the false character is stored correctly
        ReadOptions options = builder.build();
        assertEquals("The false character should be set to the supplied value",
                Character.valueOf('X'), extractFalseCharacter(options));

        // Change the false character to a different value and verify the update
        builder.setFalseCharacter('Z');
        options = builder.build();
        assertEquals("The false character should reflect the most recent value",
                Character.valueOf('Z'), extractFalseCharacter(options));

        // Setting the false character to null should result in a null value in the options
        builder.setFalseCharacter(null);
        options = builder.build();
        assertNull("A null false character should be reflected as null in the built options",
                extractFalseCharacter(options));
    }
}
