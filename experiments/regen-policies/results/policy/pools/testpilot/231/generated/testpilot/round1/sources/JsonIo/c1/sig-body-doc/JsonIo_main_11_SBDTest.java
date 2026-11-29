package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests the {@code JsonIo.main(String[])} method.
 * <p>
 * The method logs a JSON representation of the supported conversions.
 * This test replaces the internal logger with a Mockito mock and verifies that
 * the logger receives the expected {@code info} calls.
 */
public class JsonIo_main_11_SBDTest {

    @Test
    public void testMain() {
        try {
            // -----------------------------------------------------------------
            // 1. Create a mock logger (covers both SLF4J and java.util.logging APIs)
            // -----------------------------------------------------------------
            Object mockLogger = Mockito.mock(org.slf4j.Logger.class);

            // -----------------------------------------------------------------
            // 2. Replace the private static LOG field inside JsonIo with the mock
            // -----------------------------------------------------------------
            Field logField = JsonIo.class.getDeclaredField("LOG");
            logField.setAccessible(true);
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
            verify((org.slf4j.Logger) mockLogger, times(1))
                    .info(Mockito.argThat(msg -> msg != null && msg.contains("json-io supported conversions")));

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
