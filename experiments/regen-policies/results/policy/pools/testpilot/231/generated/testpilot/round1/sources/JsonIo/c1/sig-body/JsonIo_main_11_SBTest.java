package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests the {@code JsonIo.main(String[])} method.
 * The test replaces the internal static logger with a Mockito mock
 * and verifies that the method logs the expected information without throwing.
 */
public class JsonIo_main_11_SBTest {

    @Test
    public void testMain() throws Exception {
        // Create a mock SLF4J Logger
        org.slf4j.Logger mockLogger = Mockito.mock(org.slf4j.Logger.class);

        // Replace the private static final LOG field in JsonIo with the mock
        Field logField = JsonIo.class.getDeclaredField("LOG");
        logField.setAccessible(true);

        // Remove the final modifier from the field (required for Java 8+)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(logField, logField.getModifiers() & ~Modifier.FINAL);

        // Inject the mock logger
        logField.set(null, mockLogger);

        // Invoke the main method (no arguments)
        JsonIo.main(new String[0]);

        // Verify that the logger's info method was called at least twice
        // (the method logs the header and the JSON payload)
        Mockito.verify(mockLogger, Mockito.atLeast(2)).info(Mockito.anyString());
    }
}
