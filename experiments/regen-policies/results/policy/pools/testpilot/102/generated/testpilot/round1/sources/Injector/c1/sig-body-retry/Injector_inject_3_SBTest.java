package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Injector_inject_3_SBTest {

    /** Simple class used only to obtain a non‑null {@link java.lang.reflect.Field} instance. */
    private static class Dummy {
        public String dummy;
    }

    @Test
    public void testInject_nullObject_throwsJsonIoException() throws Exception {
        // Create a real‑method mock of Injector.  All internal fields are null by default.
        Injector injector = Mockito.mock(Injector.class, Mockito.CALLS_REAL_METHODS);

        // The implementation of Injector.inject() builds an error message that calls
        // field.getName() before it checks the target object.  To avoid a NullPointerException
        // we must supply a non‑null Field instance via reflection.
        Field injectorField = Injector.class.getDeclaredField("field");
        injectorField.setAccessible(true);
        Field dummyField = Dummy.class.getDeclaredField("dummy");
        injectorField.set(injector, dummyField);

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
