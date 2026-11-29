package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_skipNullFields_25_STest {

    @Test
    public void testSkipNullFields() {
        // When skipNullFields is set to true, the built WriteOptions must reflect that.
        WriteOptions optsTrue = WriteOptionsBuilder.builder()
                                                   .skipNullFields(true)
                                                   .build();
        assertTrue("skipNullFields(true) should result in options reporting true", optsTrue.isSkipNullFields());

        // When skipNullFields is set to false, the built WriteOptions must reflect false.
        WriteOptions optsFalse = WriteOptionsBuilder.builder()
                                                    .skipNullFields(false)
                                                    .build();
        assertFalse("skipNullFields(false) should result in options reporting false", optsFalse.isSkipNullFields());
    }
}
