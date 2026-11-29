package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.VarHandle;
import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

/**
 * Tests the {@code Injector#inject(Object, Object)} method.
 *
 * The test focuses on the first guard clause – when the target object is {@code null}.
 * It verifies that a {@link JsonIoException} is thrown and that the exception message
 * contains the field name supplied by {@code getName()}.
 */
public class Injector_inject_3_SBTest {

    /** Simple class used only to obtain a real {@link Field} instance for the test. */
    private static class Dummy {
        public Object myTestField;
    }

    @Test
    public void testInject() throws Exception {
        // Create a mock of Injector that calls real methods (so we test the actual logic)
        Injector injector = Mockito.mock(Injector.class, Mockito.CALLS_REAL_METHODS);

        // Stub the name‑related methods used in the exception message
        Mockito.when(injector.getName()).thenReturn("myTestField");
        Mockito.when(injector.getDisplayName()).thenReturn("myTestFieldDisplay");

        // All injection mechanisms (varHandle, methodHandle) are set to null
        // to ensure the null‑object check is the only code path exercised.
        setPrivateField(injector, "varHandle", (VarHandle) null);
        setPrivateField(injector, "useFieldSet", false);
        setPrivateField(injector, "injector", (MethodHandle) null);

        // Provide a real Field instance (the code accesses field.getName() before the null‑target check)
        Field dummyField = Dummy.class.getDeclaredField("myTestField");
        setPrivateField(injector, "field", dummyField);

        // Invoke inject with a null target – we expect a JsonIoException
        try {
            injector.inject(null, new Object());
            fail("Expected JsonIoException to be thrown because target object is null");
        } catch (JsonIoException e) {
            // Verify that the message contains the field name we stubbed
            assertEquals("Attempting to set field: myTestField on null object.", e.getMessage());
        }
    }

    /**
     * Utility method to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = Injector.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
