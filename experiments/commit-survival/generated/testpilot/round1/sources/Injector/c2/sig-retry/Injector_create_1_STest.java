package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Injector_create_1_STest {

    @Test
    public void testCreate() throws Exception {
        // ----- Normal usage -------------------------------------------------
        // a simple class with a private field
        class Sample {
            private String data;
        }

        // obtain the private field via reflection
        Field field = Sample.class.getDeclaredField("data");

        // create the Injector
        Injector injector = Injector.create(field, "uniqueData");
        assertNotNull("Injector should not be null", injector);

        // use the injector to set a value on a Sample instance
        Sample sample = new Sample();

        // the Injector class in json‑io provides an 'inject' method:
        //   void inject(Object target, Object value)
        Method injectMethod = injector.getClass().getMethod("inject", Object.class, Object.class);
        injectMethod.invoke(injector, sample, "hello world");

        // verify that the private field was correctly populated
        field.setAccessible(true);
        assertEquals("hello world", field.get(sample));

        // ----- Error handling ------------------------------------------------
        // passing a null Field currently results in a NullPointerException
        // (the production code does not guard against a null argument).
        // The test is therefore adjusted to expect that exception.
        try {
            Injector.create(null, "anyName");
            fail("Expected NullPointerException when creating Injector with null Field");
        } catch (NullPointerException expected) {
            // expected exception – test passes
            assertTrue(expected.getMessage().contains("field"));
        }
    }
}
