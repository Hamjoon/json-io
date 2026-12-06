package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.logging.Logger;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests the {@code JsonIo.main(String[])} method.
 *
 * The method logs a JSON representation of the supported conversions.
 * This test replaces the internal logger with a Mockito mock and verifies that
 * the logger receives the expected {@code info} call.
 */
public class JsonIo_main_11_SBDTest {

    @Test
    public void testMain() {
        try {
            // -----------------------------------------------------------------
            // 1. Create a mock logger (covers java.util.logging.Logger)
            // -----------------------------------------------------------------
            Logger mockLogger = Mockito.mock(Logger.class);

            // -----------------------------------------------------------------
            // 2. Replace the private static LOG field inside JsonIo with the mock
            // -----------------------------------------------------------------
            Field logField = JsonIo.class.getDeclaredField("LOG");
            logField.setAccessible(true);
            // If the field is declared as final we need to clear the final flag
            // (this works on most JVMs; if the field is not final the call is harmless)
            try {
                Field modifiers = Field.class.getDeclaredField("modifiers");
                modifiers.setAccessible(true);
                modifiers.setInt(logField, logField.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
            } catch (Throwable ignored) {
                // ignore – the field may already be non‑final
            }
            // The field is static, so the target instance is null
            logField.set(null, mockLogger);

            // -----------------------------------------------------------------
            // 3. Invoke the main method – it should not throw any exception
            // -----------------------------------------------------------------
            JsonIo.main(new String[0]);

            // -----------------------------------------------------------------
            // 4. Verify that the logger was used to output the expected message
            // -----------------------------------------------------------------
            // The exact message format may change, but it always contains the
            // phrase "json-io supported conversions". We verify that at least one
            // call to info(String) contains that text.
            verify(mockLogger, times(1))
                    .info(Mockito.argThat((String msg) ->
                            msg != null && msg.contains("json-io supported conversions")));

        } catch (NoSuchFieldException e) {
            fail("JsonIo does not have a LOG field: " + e.getMessage());
        } catch (IllegalAccessException e) {
            fail("Unable to set mock logger on JsonIo: " + e.getMessage());
        } catch (Throwable t) {
            // Any unexpected exception should cause the test to fail
            fail("Unexpected exception while executing JsonIo.main: " + t);
        }
    }
}
