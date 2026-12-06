package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_shortMetaKeys_13_SBTest {

    @Test
    public void testShortMetaKeys() throws Exception {
        // Arrange: create a builder and set shortMetaKeys to true
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.shortMetaKeys(true);

        // Act: build the WriteOptions instance
        Object writeOptions = builder.build(); // returns an instance of WriteOptions

        // Assert: the internal shortMetaKeys flag must be true
        Field shortMetaKeysField = writeOptions.getClass().getDeclaredField("shortMetaKeys");
        shortMetaKeysField.setAccessible(true);
        boolean actual = (Boolean) shortMetaKeysField.get(writeOptions);
        assertTrue("shortMetaKeys should be true after calling shortMetaKeys(true)", actual);
    }
}
