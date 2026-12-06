package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link Injector#getDisplayName()} method.
 */
public class Injector_getDisplayName_7_SBTest {

    // Simple class used only to obtain a reflective Field instance.
    private static class Dummy {
        public String foo;
    }

    @Test
    public void testGetDisplayName() throws Exception {
        // Arrange: obtain a Field to pass to the Injector constructor.
        Field field = Dummy.class.getDeclaredField("foo");
        String expectedDisplayName = "customDisplayName";

        // Act: create the Injector and retrieve its display name.
        Injector injector = new Injector(field, expectedDisplayName);
        String actualDisplayName = injector.getDisplayName();

        // Assert: the returned display name matches the one supplied to the constructor.
        assertEquals("Injector should return the display name supplied at construction",
                     expectedDisplayName, actualDisplayName);
    }
}
