package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_26_SBTest {

    @Test
    public void testForceMapOutputAsTwoArrays() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable the two‑array map output option and capture the returned builder
        WriteOptionsBuilder returned = builder.forceMapOutputAsTwoArrays(true);

        // Assert 1: the method returns the same builder instance (fluent API)
        assertSame("forceMapOutputAsTwoArrays should return the same builder instance", builder, returned);

        // Assert 2: the internal WriteOptions instance has its flag set to true
        // The builder holds a private field named "options"
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The WriteOptions class has a field named "forceMapOutputAsTwoArrays"
        Field flagField = options.getClass().getDeclaredField("forceMapOutputAsTwoArrays");
        flagField.setAccessible(true);
        boolean flagValue = (boolean) flagField.get(options);

        assertTrue("forceMapOutputAsTwoArrays flag should be true after calling the method", flagValue);
    }
}
