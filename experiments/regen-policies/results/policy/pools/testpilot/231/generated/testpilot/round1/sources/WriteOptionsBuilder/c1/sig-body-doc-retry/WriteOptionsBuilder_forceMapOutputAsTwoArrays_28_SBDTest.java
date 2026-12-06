package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Tests for {@link WriteOptionsBuilder#forceMapOutputAsTwoArrays(boolean)}.
 */
public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_28_SBDTest {

    /**
     * Retrieves the value of the {@code forceMapOutputAsTwoArrays} flag from a {@link WriteOptions}
     * instance. The implementation first tries to invoke a public accessor method (e.g.
     * {@code isForceMapOutputAsTwoArrays()} or {@code getForceMapOutputAsTwoArrays()}). If such a
     * method does not exist, it falls back to accessing a private field via reflection.
     *
     * @param options the {@link WriteOptions} instance
     * @return the current value of the flag
     * @throws Exception if reflection fails
     */
    private static boolean getForceMapOutputAsTwoArraysFlag(WriteOptions options) throws Exception {
        // Try common accessor method names
        String[] accessorNames = {"isForceMapOutputAsTwoArrays", "getForceMapOutputAsTwoArrays"};
        for (String name : accessorNames) {
            try {
                Method m = options.getClass().getMethod(name);
                return (boolean) m.invoke(options);
            } catch (NoSuchMethodException ignored) {
                // continue trying other names
            }
        }

        // Fallback to direct field access (field name may be different in different versions)
        // Attempt the original name first, then a possible alternative.
        String[] fieldNames = {"forceMapOutputAsTwoArrays", "forceMapOutputAsTwoArraysFlag"};
        for (String fieldName : fieldNames) {
            try {
                java.lang.reflect.Field f = options.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.getBoolean(options);
            } catch (NoSuchFieldException ignored) {
                // continue trying other field names
            }
        }

        throw new NoSuchFieldException("Unable to locate forceMapOutputAsTwoArrays flag via accessor or field.");
    }

    @Test
    public void testForceMapOutputAsTwoArrays() throws Exception {
        // Test with the flag set to true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.forceMapOutputAsTwoArrays(true);
        WriteOptions optionsTrue = builderTrue.build();

        boolean valueTrue = getForceMapOutputAsTwoArraysFlag(optionsTrue);
        assertTrue("forceMapOutputAsTwoArrays should be true when set to true", valueTrue);

        // Test with the flag set to false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.forceMapOutputAsTwoArrays(false);
        WriteOptions optionsFalse = builderFalse.build();

        boolean valueFalse = getForceMapOutputAsTwoArraysFlag(optionsFalse);
        assertFalse("forceMapOutputAsTwoArrays should be false when set to false", valueFalse);
    }
}
