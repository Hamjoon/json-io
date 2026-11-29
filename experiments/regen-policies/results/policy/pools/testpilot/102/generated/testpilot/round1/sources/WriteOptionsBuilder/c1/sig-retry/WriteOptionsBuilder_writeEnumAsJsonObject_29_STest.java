package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

public class WriteOptionsBuilder_writeEnumAsJsonObject_29_STest {

    @Test
    public void testWriteEnumAsJsonObject() {
        // Test with the flag set to true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.writeEnumAsJsonObject(true);
        WriteOptions optionsTrue = builderTrue.build();
        assertTrue("writeEnumAsJsonObject(true) should enable the option",
                getWriteEnumAsJsonObjectFlag(optionsTrue));

        // Test with the flag set to false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.writeEnumAsJsonObject(false);
        WriteOptions optionsFalse = builderFalse.build();
        assertFalse("writeEnumAsJsonObject(false) should disable the option",
                getWriteEnumAsJsonObjectFlag(optionsFalse));
    }

    /**
     * Retrieves the value of the writeEnumAsJsonObject flag from a WriteOptions instance.
     * This method uses reflection to stay compatible with different versions of the library
     * that may expose the flag via either {@code isWriteEnumAsJsonObject()} or {@code getWriteEnumAsJsonObject()}.
     *
     * @param options the WriteOptions instance
     * @return the boolean flag value
     */
    private boolean getWriteEnumAsJsonObjectFlag(WriteOptions options) {
        try {
            // Preferred accessor name in newer versions
            Method m = options.getClass().getMethod("isWriteEnumAsJsonObject");
            return (Boolean) m.invoke(options);
        } catch (Exception ignored) {
            // Fallback for older versions that may use a getter
            try {
                Method m = options.getClass().getMethod("getWriteEnumAsJsonObject");
                return (Boolean) m.invoke(options);
            } catch (Exception ex) {
                fail("WriteOptions does not provide a method to read the writeEnumAsJsonObject flag");
                return false; // Unreachable, but required for compilation
            }
        }
    }
}
