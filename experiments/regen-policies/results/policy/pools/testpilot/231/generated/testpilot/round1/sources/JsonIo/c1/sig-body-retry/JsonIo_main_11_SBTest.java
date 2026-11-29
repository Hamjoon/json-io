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

    /** Minimal interface matching the logger's {@code info(String)} method. */
    private interface LoggerLike {
        void info(String msg);
    }

    @Test
    public void testMain() throws Exception {
        // Obtain the private static final LOG field in JsonIo
        Field logField = JsonIo.class.getDeclaredField("LOG");
        logField.setAccessible(true);

        // Remove the final modifier (required for Java 8+)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(logField, logField.getModifiers() & ~Modifier.FINAL);

        // Create a Mockito mock of the actual logger class (no direct SLF4J dependency)
        Class<?> loggerClass = logField.getType();               // e.g., org.slf4j.Logger
        Object mockLogger = Mockito.mock(loggerClass);

        // Inject the mock logger into JsonIo
        logField.set(null, mockLogger);

        // Run the main method (no arguments)
        JsonIo.main(new String[0]);

        // Verify that the logger's info method was called at least twice
        LoggerLike loggerLike = (LoggerLike) mockLogger;        // safe cast – method signatures match
        Mockito.verify(loggerLike, Mockito.atLeast(2)).info(Mockito.anyString());
    }
}
