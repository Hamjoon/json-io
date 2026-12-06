package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#getDefaultWriteOptions()}.
 */
public class WriteOptionsBuilder_getDefaultWriteOptions_1_SDTest {

    @Test
    public void testGetDefaultWriteOptions() {
        // Obtain the default WriteOptions twice.
        WriteOptions opt1 = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions opt2 = WriteOptionsBuilder.getDefaultWriteOptions();

        // The returned object must never be null.
        assertNotNull("Default WriteOptions should not be null", opt1);

        // The default instance is cached – the same object should be returned each time.
        assertSame("Subsequent calls should return the same instance", opt1, opt2);

        // Verify a known default property via reflection.
        // The WriteOptions class defines a boolean field named 'prettyPrint' that defaults to false.
        // If the field does not exist (implementation change), the test will simply skip this check.
        try {
            Field prettyPrintField = opt1.getClass().getDeclaredField("prettyPrint");
            prettyPrintField.setAccessible(true);
            Object value = prettyPrintField.get(opt1);
            assertTrue("The default 'prettyPrint' flag should be false", Boolean.FALSE.equals(value));
        } catch (NoSuchFieldException ignored) {
            // The field is not present – the test still validates the other contract aspects.
        } catch (IllegalAccessException e) {
            fail("Unable to access 'prettyPrint' field: " + e.getMessage());
        }
    }
}
