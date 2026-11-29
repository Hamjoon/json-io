package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_skipNullFields_25_STest {

    @Test
    public void testSkipNullFields() {
        // When skipNullFields is set to true, the built WriteOptions must reflect that.
        WriteOptions optsTrue = new WriteOptionsBuilder()
                                   .skipNullFields(true)
                                   .build();
        assertTrue("skipNullFields(true) should result in options reporting true", optsTrue.isSkipNullFields());

        // When skipNullFields is set to false, the built WriteOptions must reflect false.
        WriteOptions optsFalse = new WriteOptionsBuilder()
                                    .skipNullFields(false)
                                    .build();
        assertFalse("skipNullFields(false) should result in options reporting false", optsFalse.isSkipNullFields());
    }
}
