package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_44_STest {

    @Test
    public void testLongDateFormat() {
        // Obtain a fresh builder – the API provides a public constructor.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Verify that the fluent API returns the same builder instance.
        WriteOptionsBuilder returned = builder.longDateFormat();
        assertSame("longDateFormat() should return the same builder instance", builder, returned);

        // Build the WriteOptions and verify the longDateFormat flag is set.
        WriteOptions options = builder.build();
        assertTrue("WriteOptions should have longDateFormat enabled", options.isLongDateFormat());

        // The shortDateFormat flag must be disabled when longDateFormat is enabled.
        // Use reflection so the test compiles even if the getter is absent in the library version.
        try {
            java.lang.reflect.Method shortFlag = options.getClass().getMethod("isShortDateFormat");
            boolean shortEnabled = (Boolean) shortFlag.invoke(options);
            assertFalse("WriteOptions should not have shortDateFormat enabled when longDateFormat is set",
                    shortEnabled);
        } catch (NoSuchMethodException ignored) {
            // The method does not exist in this version – nothing to assert.
        } catch (Exception e) {
            fail("Unexpected exception while checking shortDateFormat: " + e);
        }
    }
}
