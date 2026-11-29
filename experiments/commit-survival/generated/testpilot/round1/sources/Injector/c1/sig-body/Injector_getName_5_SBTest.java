package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Injector_getName_5_SBTest {

    @Test
    public void testGetName() throws Exception {
        // Arrange: create a mock Field that returns a known name
        Field mockField = Mockito.mock(Field.class);
        Mockito.when(mockField.getName()).thenReturn("myTestField");

        // Find a constructor of Injector that accepts a Field as its first argument
        Constructor<Injector> ctor = null;
        for (Constructor<?> c : Injector.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length > 0 && params[0] == Field.class) {
                //noinspection unchecked
                ctor = (Constructor<Injector>) c;
                break;
            }
        }
        assertNotNull("Unable to locate a suitable Injector constructor", ctor);

        // Prepare arguments for the constructor (mock Field + nulls for any other parameters)
        Object[] args = new Object[ctor.getParameterCount()];
        args[0] = mockField;
        for (int i = 1; i < args.length; i++) {
            args[i] = null;
        }

        // Act: instantiate Injector and invoke getName()
        ctor.setAccessible(true);
        Injector injector = ctor.newInstance(args);
        String actualName = injector.getName();

        // Assert: the name returned matches the mock field's name
        assertEquals("myTestField", actualName);
    }
}
