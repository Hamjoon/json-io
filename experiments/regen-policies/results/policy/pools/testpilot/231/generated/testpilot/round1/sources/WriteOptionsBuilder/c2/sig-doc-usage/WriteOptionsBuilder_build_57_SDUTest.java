package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_57_SDUTest {

    @Test
    public void testBuild() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // The builder should not be sealed before build()
        java.lang.reflect.Field sealedField = WriteOptionsBuilder.class.getDeclaredField("sealed");
        sealedField.setAccessible(true);
        assertFalse("Builder must be unsealed before build()", (Boolean) sealedField.get(builder));

        // Build the WriteOptions instance
        Object writeOptions = builder.build();

        // Verify that a non‑null WriteOptions object is returned
        assertNotNull("build() must return a non‑null WriteOptions instance", writeOptions);

        // After build() the builder must be sealed – further configuration attempts should fail
        assertTrue("Builder must be sealed after build()", (Boolean) sealedField.get(builder));
    }
}
