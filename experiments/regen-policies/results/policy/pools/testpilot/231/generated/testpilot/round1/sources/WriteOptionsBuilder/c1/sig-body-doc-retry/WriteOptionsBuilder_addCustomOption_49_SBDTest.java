package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addCustomOption_49_SBDTest {

    @Test
    public void testAddCustomOption() {
        // create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // 1) Adding a custom option should store the key/value pair
        // -----------------------------------------------------------------
        builder.addCustomOption("myKey", "myValue");
        WriteOptions opts = builder.build();

        // Use the public accessor to verify the value is stored
        assertThat("custom option should be present after addition",
                opts.getCustomOption("myKey"), is((Object) "myValue"));

        // -----------------------------------------------------------------
        // 2) Adding a custom option with a null value should remove the key
        // -----------------------------------------------------------------
        builder.addCustomOption("myKey", null);
        WriteOptions optsAfterRemoval = builder.build();

        // The accessor should now return null, indicating the key was removed
        assertThat("custom option should be removed when a null value is supplied",
                optsAfterRemoval.getCustomOption("myKey"), nullValue());

        // -----------------------------------------------------------------
        // 3) Adding a null key must throw JsonIoException
        // -----------------------------------------------------------------
        try {
            builder.addCustomOption(null, "someValue");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), containsString("Custom option key must not be null"));
        }
    }
}
