package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.*;

public class Injector_create_1_STest {

    @Test
    public void testCreate() throws Exception {
        // ----- normal (happy‑path) case -----
        // a simple class with a public field
        class Sample {
            public String name;
        }

        // obtain the Field instance for Sample.name
        Field sampleField = Sample.class.getDeclaredField("name");

        // invoke the static factory method
        Injector injector = Injector.create(sampleField, "uniqueFieldName");

        // the factory must return a non‑null Injector
        assertNotNull("Injector should not be null", injector);

        // verify that the Injector stores the original Field
        Field injectorField = Injector.class.getDeclaredField("field");
        injectorField.setAccessible(true);
        assertSame("Injector should hold the same Field instance",
                sampleField, injectorField.get(injector));

        // verify that the unique field name is stored correctly
        Field nameField = Injector.class.getDeclaredField("uniqueFieldName");
        nameField.setAccessible(true);
        assertEquals("Injector should store the supplied unique field name",
                "uniqueFieldName", nameField.get(injector));

        // ----- error case -----
        // passing a null Field should result in a NullPointerException
        try {
            Injector.create(null, "anyName");
            fail("Expected NullPointerException when field argument is null");
        } catch (NullPointerException expected) {
            // expected exception – test passes
            assertThat(expected.getMessage(), containsString("field"));
        } catch (JsonIoException unexpected) {
            // If the implementation ever changes to throw JsonIoException, fail the test
            fail("Expected NullPointerException, but got JsonIoException: " + unexpected.getMessage());
        }
    }
}
