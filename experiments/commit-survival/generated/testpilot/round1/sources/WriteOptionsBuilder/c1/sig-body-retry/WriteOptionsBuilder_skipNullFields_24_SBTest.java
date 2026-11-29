package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_skipNullFields_24_SBTest {

    @Test
    public void testSkipNullFields() {
        // Create a builder and enable skipping of null fields
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.skipNullFields(true);
        WriteOptions optsTrue = builder.build();

        // Verify that the option was set to true
        assertTrue("skipNullFields should be true after calling skipNullFields(true)",
                optsTrue.isSkipNullFields());

        // Change the setting to false and verify it updates correctly
        builder.skipNullFields(false);
        WriteOptions optsFalse = builder.build();

        // Verify that the option was set to false
        assertFalse("skipNullFields should be false after calling skipNullFields(false)",
                optsFalse.isSkipNullFields());
    }
}
