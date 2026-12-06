package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_closeStream_31_SBTest {

    @Test
    public void testCloseStream() throws Exception {
        // Create a builder and set closeStream to true
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        builderTrue.closeStream(true);

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsTrue = optionsField.get(builderTrue);

        // Verify that the internal closeStream flag is true
        Field closeStreamField = optionsTrue.getClass().getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);
        assertTrue("closeStream should be true after calling closeStream(true)", (Boolean) closeStreamField.get(optionsTrue));

        // Now test the false case
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        builderFalse.closeStream(false);
        Object optionsFalse = optionsField.get(builderFalse);
        assertFalse("closeStream should be false after calling closeStream(false)", (Boolean) closeStreamField.get(optionsFalse));
    }
}
