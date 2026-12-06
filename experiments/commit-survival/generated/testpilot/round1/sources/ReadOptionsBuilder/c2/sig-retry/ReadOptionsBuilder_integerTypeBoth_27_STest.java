package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_27_STest {

    /**
     * Retrieves the enum value that represents the integer‑type handling from a {@link ReadOptions}
     * instance via reflection.  The exact field name varies between library versions, so we try a
     * few common candidates.
     */
    private static Object getIntegerTypeEnum(ReadOptions options) throws Exception {
        String[] possibleNames = {"integerType", "intType", "integerTypeMode", "integerTypeSetting"};
        for (String name : possibleNames) {
            try {
                Field f = options.getClass().getDeclaredField(name);
                f.setAccessible(true);
                return f.get(options);
            } catch (NoSuchFieldException ignored) {
                // try the next candidate
            }
        }
        throw new NoSuchFieldException("Unable to locate the integer‑type field in " + options.getClass());
    }

    @Test
    public void testIntegerTypeBoth() throws Exception {
        // Build a ReadOptions instance with integerTypeBoth() enabled
        ReadOptions options = new ReadOptionsBuilder()
                .integerTypeBoth()
                .build();

        // Verify that the integer type handling is set to BOTH (by inspecting the enum name)
        Object intType = getIntegerTypeEnum(options);
        assertNotNull("The integer‑type enum should be present", intType);
        assertEquals("integerTypeBoth() should configure the integer type to BOTH",
                "BOTH", intType.toString());

        // Verify that a subsequent call to integerTypeBoth() does not change the setting
        ReadOptions overridden = new ReadOptionsBuilder()
                .integerTypeBoth()   // first call
                .integerTypeBoth()   // second call – should leave the setting as BOTH
                .build();

        Object intTypeOverridden = getIntegerTypeEnum(overridden);
        assertNotNull("The integer‑type enum should still be present after the second call", intTypeOverridden);
        assertEquals("The last call to integerTypeBoth() must leave the type as BOTH",
                "BOTH", intTypeOverridden.toString());
    }
}
