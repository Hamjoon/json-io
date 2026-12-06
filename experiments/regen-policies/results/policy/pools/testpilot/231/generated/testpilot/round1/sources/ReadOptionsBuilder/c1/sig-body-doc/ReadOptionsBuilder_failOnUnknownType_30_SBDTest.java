package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#failOnUnknownType(boolean)}.
 */
public class ReadOptionsBuilder_failOnUnknownType_30_SBDTest {

    @Test
    public void testFailOnUnknownType() throws Exception {
        // Builder with failOnUnknownType set to true
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        ReadOptions optionsTrue = builderTrue.failOnUnknownType(true).build();

        // Verify the flag is true – try the public accessor first, fall back to reflection
        boolean flagTrue;
        try {
            // The public accessor exists in recent versions
            flagTrue = optionsTrue.isFailOnUnknownType();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Use reflection to read the private field
            Field f = optionsTrue.getClass().getDeclaredField("failOnUnknownType");
            f.setAccessible(true);
            flagTrue = (Boolean) f.get(optionsTrue);
        }
        assertTrue("failOnUnknownType should be true when set to true", flagTrue);

        // Builder with failOnUnknownType set to false
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        ReadOptions optionsFalse = builderFalse.failOnUnknownType(false).build();

        // Verify the flag is false – same approach as above
        boolean flagFalse;
        try {
            flagFalse = optionsFalse.isFailOnUnknownType();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            Field f = optionsFalse.getClass().getDeclaredField("failOnUnknownType");
            f.setAccessible(true);
            flagFalse = (Boolean) f.get(optionsFalse);
        }
        assertFalse("failOnUnknownType should be false when set to false", flagFalse);
    }
}
