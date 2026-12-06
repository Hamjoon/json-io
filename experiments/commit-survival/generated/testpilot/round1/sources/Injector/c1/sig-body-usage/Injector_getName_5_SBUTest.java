package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests the {@link Injector#getName()} method.
 */
public class Injector_getName_5_SBUTest {

    @Test
    public void testGetName() throws Exception {
        // Create a mock java.lang.reflect.Field that returns a known name
        Field mockField = Mockito.mock(Field.class);
        Mockito.when(mockField.getName()).thenReturn("mockedFieldName");

        // Create a mock Injector that calls real methods (so getName() will execute)
        Injector injector = Mockito.mock(Injector.class, Mockito.CALLS_REAL_METHODS);

        // Inject the mocked Field into the Injector instance via reflection
        java.lang.reflect.Field injectorField = Injector.class.getDeclaredField("field");
        injectorField.setAccessible(true);
        injectorField.set(injector, mockField);

        // Verify that getName() returns the name supplied by the mocked Field
        String name = injector.getName();
        assertEquals("mockedFieldName", name);
    }
}
