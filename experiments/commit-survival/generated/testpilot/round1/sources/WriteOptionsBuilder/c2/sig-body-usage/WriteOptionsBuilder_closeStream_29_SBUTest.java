package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_29_SBUTest {

    @Test
    public void testCloseStream() throws Exception {
        // Test with closeStream set to true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.closeStream(true);
        Object optionsTrue = builderTrue.build(); // returns WriteOptions
        Field fieldTrue = optionsTrue.getClass().getDeclaredField("closeStream");
        fieldTrue.setAccessible(true);
        assertTrue("closeStream should be true when set to true", (Boolean) fieldTrue.get(optionsTrue));

        // Test with closeStream set to false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.closeStream(false);
        Object optionsFalse = builderFalse.build(); // returns WriteOptions
        Field fieldFalse = optionsFalse.getClass().getDeclaredField("closeStream");
        fieldFalse.setAccessible(true);
        assertFalse("closeStream should be false when set to false", (Boolean) fieldFalse.get(optionsFalse));
    }
}
