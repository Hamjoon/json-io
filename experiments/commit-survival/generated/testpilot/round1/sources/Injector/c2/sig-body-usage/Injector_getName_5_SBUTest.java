package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class Injector_getName_5_SBUTest {

    @Test
    public void testGetName() throws Exception {
        // Dummy class with a known field name
        class Dummy {
            public String sampleField;
        }

        // Obtain the Field instance for the dummy field
        Field sampleField = Dummy.class.getDeclaredField("sampleField");

        // Create a mock Injector that will invoke real methods
        Injector injector = Mockito.mock(Injector.class, Mockito.CALLS_REAL_METHODS);

        // Inject the Field into the private 'field' member of Injector via reflection
        java.lang.reflect.Field injectorField = Injector.class.getDeclaredField("field");
        injectorField.setAccessible(true);
        injectorField.set(injector, sampleField);

        // Call getName() and verify it returns the expected field name
        String name = injector.getName();
        assertEquals("sampleField", name);
    }
}
