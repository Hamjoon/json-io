package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_skipNullFields_27_SBDTest {

    @Test
    public void testSkipNullFields() {
        // When skipNullFields is set to true, the built WriteOptions should reflect that
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.skipNullFields(true).build();
        assertTrue("skipNullFields should be true when set to true", optionsTrue.isSkipNullFields());

        // When skipNullFields is set to false, the built WriteOptions should reflect that
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.skipNullFields(false).build();
        assertFalse("skipNullFields should be false when set to false", optionsFalse.isSkipNullFields());
    }
}
