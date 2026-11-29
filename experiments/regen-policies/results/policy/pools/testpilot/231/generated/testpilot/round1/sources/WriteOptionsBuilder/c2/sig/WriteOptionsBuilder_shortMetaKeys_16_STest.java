package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_shortMetaKeys_16_STest {

    @Test
    public void testShortMetaKeys() throws Exception {
        // true case
        WriteOptionsBuilder builderTrue = WriteOptionsBuilder.builder()
                                                             .shortMetaKeys(true);
        WriteOptions optsTrue = builderTrue.build();

        Field shortMetaField = WriteOptions.class.getDeclaredField("shortMetaKeys");
        shortMetaField.setAccessible(true);
        boolean shortMetaValueTrue = (Boolean) shortMetaField.get(optsTrue);
        assertTrue("shortMetaKeys should be true when set to true", shortMetaValueTrue);

        // false case
        WriteOptionsBuilder builderFalse = WriteOptionsBuilder.builder()
                                                              .shortMetaKeys(false);
        WriteOptions optsFalse = builderFalse.build();

        boolean shortMetaValueFalse = (Boolean) shortMetaField.get(optsFalse);
        assertFalse("shortMetaKeys should be false when set to false", shortMetaValueFalse);
    }
}
