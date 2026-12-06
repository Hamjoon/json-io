package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_31_STest {

    @Test
    public void testWriteEnumAsJsonObject() {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Verify that the fluent API returns the same builder instance
        WriteOptionsBuilder returned = builder.writeEnumAsJsonObject(true);
        assertSame("writeEnumAsJsonObject should return the same builder for chaining", builder, returned);

        // Build the options and verify the flag is set to true
        WriteOptions optsTrue = builder.build();
        // The WriteOptions class exposes the flag via an accessor; use the public getter if available
        // If the getter is named differently, reflection fallback is used.
        boolean flagTrue;
        try {
            flagTrue = optsTrue.isWriteEnumAsJsonObject();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Fallback to reflection for older versions
            try {
                java.lang.reflect.Method m = optsTrue.getClass().getMethod("isWriteEnumAsJsonObject");
                flagTrue = (Boolean) m.invoke(optsTrue);
            } catch (Exception ex) {
                throw new AssertionError("Unable to read writeEnumAsJsonObject flag from WriteOptions", ex);
            }
        }
        assertTrue("writeEnumAsJsonObject(true) should result in flag true", flagTrue);

        // Now test the false case
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder();
        builder2.writeEnumAsJsonObject(false);
        WriteOptions optsFalse = builder2.build();

        boolean flagFalse;
        try {
            flagFalse = optsFalse.isWriteEnumAsJsonObject();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            try {
                java.lang.reflect.Method m = optsFalse.getClass().getMethod("isWriteEnumAsJsonObject");
                flagFalse = (Boolean) m.invoke(optsFalse);
            } catch (Exception ex) {
                throw new AssertionError("Unable to read writeEnumAsJsonObject flag from WriteOptions", ex);
            }
        }
        assertFalse("writeEnumAsJsonObject(false) should result in flag false", flagFalse);
    }
}
