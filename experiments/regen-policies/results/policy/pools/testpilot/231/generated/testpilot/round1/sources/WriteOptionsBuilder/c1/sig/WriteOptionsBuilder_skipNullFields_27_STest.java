package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_skipNullFields_27_STest {

    @Test
    public void testSkipNullFields() {
        // Verify fluent return and true setting
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();
        WriteOptionsBuilder returned = builder.skipNullFields(true);
        assertSame("skipNullFields should return the same builder instance", builder, returned);
        WriteOptions optsTrue = builder.build();
        assertTrue("skipNullFields(true) should result in options.isSkipNullFields() == true",
                optsTrue.isSkipNullFields());

        // Verify false setting in a fresh builder
        WriteOptionsBuilder builder2 = WriteOptionsBuilder.builder().skipNullFields(false);
        WriteOptions optsFalse = builder2.build();
        assertFalse("skipNullFields(false) should result in options.isSkipNullFields() == false",
                optsFalse.isSkipNullFields());
    }
}
