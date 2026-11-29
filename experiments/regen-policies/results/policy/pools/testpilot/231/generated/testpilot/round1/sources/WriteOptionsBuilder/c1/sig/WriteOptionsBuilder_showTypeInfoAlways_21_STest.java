package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code showTypeInfoAlways()} method of {@link WriteOptionsBuilder}.
 * The method should configure the builder so that the resulting {@link WriteOptions}
 * instance reports {@link WriteOptions.TypeInfo#ALWAYS} for its type‑info setting.
 */
public class WriteOptionsBuilder_showTypeInfoAlways_21_STest {

    @Test
    public void testShowTypeInfoAlways() {
        // Build a WriteOptions instance with the showTypeInfoAlways() flag enabled
        WriteOptions options = new WriteOptionsBuilder()
                                    .showTypeInfoAlways()
                                    .build();

        // Verify that the type‑info setting is ALWAYS
        assertEquals("The builder should set typeInfo to ALWAYS",
                     WriteOptions.TypeInfo.ALWAYS,
                     options.getTypeInfo());
    }
}
