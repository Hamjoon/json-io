package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_skipNullFields_24_STest {

    @Test
    public void testSkipNullFields() {
        // Default builder – the flag should be false
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertFalse("By default skipNullFields should be false", defaultOptions.isSkipNullFields());

        // Explicitly enable skipping of null fields
        WriteOptions skipTrue = new WriteOptionsBuilder()
                .skipNullFields(true)
                .build();
        assertTrue("skipNullFields(true) should set the flag to true", skipTrue.isSkipNullFields());

        // Explicitly disable skipping of null fields
        WriteOptions skipFalse = new WriteOptionsBuilder()
                .skipNullFields(false)
                .build();
        assertFalse("skipNullFields(false) should set the flag to false", skipFalse.isSkipNullFields());
    }
}
