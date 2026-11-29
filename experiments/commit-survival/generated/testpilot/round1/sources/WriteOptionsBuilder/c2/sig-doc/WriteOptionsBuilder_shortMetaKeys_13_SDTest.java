package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_shortMetaKeys_13_SDTest {

    @Test
    public void testShortMetaKeys() throws Exception {
        // ----- test with shortMetaKeys set to true -----
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.shortMetaKeys(true);
        WriteOptions optionsTrue = builderTrue.build();

        // Use reflection to read the private field (avoids dependence on a specific getter name)
        Field fTrue = WriteOptions.class.getDeclaredField("shortMetaKeys");
        fTrue.setAccessible(true);
        boolean shortMetaTrue = (Boolean) fTrue.get(optionsTrue);
        assertTrue("shortMetaKeys should be true after calling shortMetaKeys(true)", shortMetaTrue);

        // ----- test with shortMetaKeys set to false -----
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.shortMetaKeys(false);
        WriteOptions optionsFalse = builderFalse.build();

        Field fFalse = WriteOptions.class.getDeclaredField("shortMetaKeys");
        fFalse.setAccessible(true);
        boolean shortMetaFalse = (Boolean) fFalse.get(optionsFalse);
        assertFalse("shortMetaKeys should be false after calling shortMetaKeys(false)", shortMetaFalse);
    }
}
