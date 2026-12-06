package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_skipNullFields_27_SBDTest {

    @Test
    public void testSkipNullFields() throws Exception {
        // true -> null fields should be skipped
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optsTrue = builderTrue.skipNullFields(true).build();

        Field fTrue = WriteOptions.class.getDeclaredField("skipNullFields");
        fTrue.setAccessible(true);
        assertTrue("skipNullFields should be true when set to true", (Boolean) fTrue.get(optsTrue));

        // false -> null fields should be written
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optsFalse = builderFalse.skipNullFields(false).build();

        Field fFalse = WriteOptions.class.getDeclaredField("skipNullFields");
        fFalse.setAccessible(true);
        assertFalse("skipNullFields should be false when set to false", (Boolean) fFalse.get(optsFalse));
    }
}
