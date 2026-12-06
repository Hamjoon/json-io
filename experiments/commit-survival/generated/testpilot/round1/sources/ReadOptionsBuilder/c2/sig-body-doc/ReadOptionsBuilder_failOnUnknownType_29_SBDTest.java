package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_29_SBDTest {

    @Test
    public void testFailOnUnknownType() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – enable the flag and build the options object
        Object optionsEnabled = builder.failOnUnknownType(true).build();

        // Assert – the internal flag must be true
        Field flagField = optionsEnabled.getClass().getDeclaredField("failOnUnknownType");
        flagField.setAccessible(true);
        assertTrue("failOnUnknownType should be true when enabled", (Boolean) flagField.get(optionsEnabled));

        // Act – disable the flag and build a new options object
        Object optionsDisabled = new ReadOptionsBuilder().failOnUnknownType(false).build();

        // Assert – the internal flag must be false
        Field flagField2 = optionsDisabled.getClass().getDeclaredField("failOnUnknownType");
        flagField2.setAccessible(true);
        assertFalse("failOnUnknownType should be false when disabled", (Boolean) flagField2.get(optionsDisabled));
    }
}
