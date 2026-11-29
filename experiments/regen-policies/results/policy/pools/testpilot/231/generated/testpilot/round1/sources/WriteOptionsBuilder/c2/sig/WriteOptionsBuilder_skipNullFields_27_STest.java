package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_skipNullFields_27_STest {

    @Test
    public void testSkipNullFields() throws Exception {
        // Create a builder and enable skipping of null fields
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();
        builder.skipNullFields(true);
        Object optionsTrue = builder.build();

        // Verify that the internal flag is set to true
        Field flagField = optionsTrue.getClass().getDeclaredField("skipNullFields");
        flagField.setAccessible(true);
        assertTrue("skipNullFields should be true after calling skipNullFields(true)",
                (Boolean) flagField.get(optionsTrue));

        // Now set the flag to false and verify it is cleared
        builder.skipNullFields(false);
        Object optionsFalse = builder.build();

        // Verify that the internal flag is set to false
        Field flagField2 = optionsFalse.getClass().getDeclaredField("skipNullFields");
        flagField2.setAccessible(true);
        assertFalse("skipNullFields should be false after calling skipNullFields(false)",
                (Boolean) flagField2.get(optionsFalse));
    }
}
