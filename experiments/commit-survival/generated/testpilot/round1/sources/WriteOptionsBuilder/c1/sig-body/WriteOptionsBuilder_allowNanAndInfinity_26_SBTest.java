package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_allowNanAndInfinity_26_SBTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // Create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Obtain the private 'options' field that the builder manipulates
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Obtain the private 'allowNanAndInfinity' flag inside the options object
        Field allowField = options.getClass().getDeclaredField("allowNanAndInfinity");
        allowField.setAccessible(true);

        // Verify the default value (the library defaults it to false)
        assertFalse("Default allowNanAndInfinity should be false",
                (boolean) allowField.get(options));

        // Set the flag to true via the builder method and verify
        builder.allowNanAndInfinity(true);
        assertTrue("allowNanAndInfinity should be true after setting true",
                (boolean) allowField.get(options));

        // Set the flag back to false and verify again
        builder.allowNanAndInfinity(false);
        assertFalse("allowNanAndInfinity should be false after setting false",
                (boolean) allowField.get(options));
    }
}
