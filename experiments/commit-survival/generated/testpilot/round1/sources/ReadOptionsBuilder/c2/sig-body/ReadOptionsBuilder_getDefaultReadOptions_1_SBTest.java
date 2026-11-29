package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_SBTest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default options twice and verify they are the same instance
        ReadOptions first = ReadOptionsBuilder.getDefaultReadOptions();
        assertNotNull("First default ReadOptions should not be null", first);

        ReadOptions second = ReadOptionsBuilder.getDefaultReadOptions();
        assertNotNull("Second default ReadOptions should not be null", second);

        // The builder is documented to return a static singleton instance
        assertSame("Multiple calls must return the identical default instance", first, second);

        // Verify that the returned instance is the exact object stored in the private static field
        try {
            Field defField = ReadOptionsBuilder.class.getDeclaredField("defReadOptions");
            defField.setAccessible(true);
            Object internalDef = defField.get(null);
            assertSame("Returned instance should be the same as the internal defReadOptions field", internalDef, first);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access internal defReadOptions field via reflection: " + e);
        }

        // Basic sanity check: the default options should have a non‑null toString()
        // (ensures the object is fully constructed and not a proxy)
        assertNotNull("toString() of default ReadOptions should not be null", first.toString());
    }
}
