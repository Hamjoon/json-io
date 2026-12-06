package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import org.mockito.Mockito;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class JsonIo_main_11_SBUTest {

    @Test
    public void testMain() throws Exception {
        // Create a mock logger to capture the LOG.info calls made by JsonIo.main(...)
        Logger mockLogger = Mockito.mock(Logger.class);

        // Replace the private static final LOG field in JsonIo with our mock
        Field logField = JsonIo.class.getDeclaredField("LOG");
        logField.setAccessible(true);

        // Remove the final modifier (required for Java versions where the field is final)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(logField, logField.getModifiers() & ~Modifier.FINAL);

        // Preserve the original logger so we can restore it after the test
        Object originalLogger = logField.get(null);
        logField.set(null, mockLogger);

        try {
            // Execute the method under test
            JsonIo.main(new String[0]);

            // Verify that the logger was used to output the expected messages
            // 1. The header message containing the phrase "json-io supported conversions"
            Mockito.verify(mockLogger, Mockito.atLeastOnce())
                    .info(Mockito.argThat(msg -> msg != null && msg.contains("json-io supported conversions")));

            // 2. The JSON payload – we only assert that a second info call was made with a JSON‑like string
            Mockito.verify(mockLogger, Mockito.atLeastOnce())
                    .info(Mockito.argThat(msg -> msg != null && msg.trim().startsWith("{") && msg.trim().endsWith("}")));

        } finally {
            // Restore the original logger to avoid side‑effects on other tests
            logField.set(null, originalLogger);
        }
    }
}
