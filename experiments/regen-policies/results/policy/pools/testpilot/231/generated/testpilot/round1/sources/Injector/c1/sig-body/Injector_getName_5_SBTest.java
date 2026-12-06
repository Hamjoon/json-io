package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

public class Injector_getName_5_SBTest {

    @Test
    public void testGetName() throws Exception {
        // Arrange: create a dummy class with a known field name
        class Dummy {
            public int sampleField;
        }

        // Obtain the Field instance for the known field
        Field field = Dummy.class.getDeclaredField("sampleField");

        // Use reflection to locate a constructor that accepts a Field (the public API may not expose it)
        Constructor<Injector> ctor = Injector.class.getDeclaredConstructor(Field.class);
        ctor.setAccessible(true);

        // Act: instantiate the Injector with the field and retrieve its name
        Injector injector = ctor.newInstance(field);
        String name = injector.getName();

        // Assert: the name returned by getName() must match the field's name
        assertEquals("sampleField", name);
    }
}
