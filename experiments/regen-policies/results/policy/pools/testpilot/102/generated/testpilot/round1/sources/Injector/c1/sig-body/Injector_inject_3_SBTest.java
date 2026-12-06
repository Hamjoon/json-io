package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class Injector_inject_3_SBTest {

    @Test
    public void testInject_nullObject_throwsJsonIoException() {
        // Create a real‑method mock of Injector. All internal fields (field, varHandle, etc.)
        // will be null, which is fine because the null‑object check happens before they are used.
        Injector injector = Mockito.mock(Injector.class, Mockito.CALLS_REAL_METHODS);

        try {
            // The object argument is null, so we expect a JsonIoException.
            injector.inject(null, "anyValue");
            fail("Expected JsonIoException to be thrown when target object is null");
        } catch (JsonIoException e) {
            // Verify that the exception message contains the expected prefix.
            String msg = e.getMessage();
            assertNotNull("Exception message should not be null", msg);
            assertTrue("Exception message should mention attempting to set a field",
                    msg.contains("Attempting to set field:"));
        } catch (Throwable t) {
            fail("Expected JsonIoException, but caught: " + t);
        }
    }
}
