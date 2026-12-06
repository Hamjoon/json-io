package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Test that the {@link ReadOptionsBuilder#failOnUnknownType(boolean)} flag is correctly
 * transferred to the built {@link ReadOptions} instance.
 *
 * The original test accessed a non‑existent private field.  The implementation
 * exposes the flag via a public accessor (either {@code isFailOnUnknownType()}
 * or {@code getFailOnUnknownType()}).  This test uses reflection to call whichever
 * accessor is present, keeping the test robust against future implementation
 * changes while still avoiding direct field access.
 */
public class ReadOptionsBuilder_failOnUnknownType_30_SBUTest {

    @Test
    public void testFailOnUnknownType() throws Exception {
        // true case
        ReadOptions optsTrue = new ReadOptionsBuilder()
                .failOnUnknownType(true)
                .build();

        // false case
        ReadOptions optsFalse = new ReadOptionsBuilder()
                .failOnUnknownType(false)
                .build();

        // Verify the flag via the public accessor (isXxx or getXxx)
        assertTrue("failOnUnknownType should be true when set to true",
                readFlag(optsTrue));
        assertFalse("failOnUnknownType should be false when set to false",
                readFlag(optsFalse));
    }

    /**
     * Retrieves the value of the {@code failOnUnknownType} flag from a {@link ReadOptions}
     * instance using the public accessor that the library provides.
     *
     * @param opts the {@code ReadOptions} instance
     * @return the flag value
     * @throws Exception if neither accessor method is found (which would indicate a
     *                   breaking change in the library)
     */
    private static boolean readFlag(ReadOptions opts) throws Exception {
        try {
            // Preferred JavaBean style for boolean properties
            Method m = ReadOptions.class.getMethod("isFailOnUnknownType");
            return (Boolean) m.invoke(opts);
        } catch (NoSuchMethodException e) {
            // Fallback to a getter named getFailOnUnknownType()
            Method m = ReadOptions.class.getMethod("getFailOnUnknownType");
            return (Boolean) m.invoke(opts);
        }
    }
}
