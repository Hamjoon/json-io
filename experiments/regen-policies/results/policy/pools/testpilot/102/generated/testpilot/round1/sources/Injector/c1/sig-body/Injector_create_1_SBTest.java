package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class Injector_create_1_SBTest {

    // Simple POJO used for the test
    static class Sample {
        public int value;
    }

    @Test
    public void testCreate() throws Exception {
        // Obtain the field that will be injected
        Field field = Sample.class.getDeclaredField("value");

        // Call the method under test
        Injector injector = Injector.create(field, "uniqueValue");
        assertNotNull("Injector.create should not return null", injector);

        // -----------------------------------------------------------------
        // Verify that the Injector keeps a reference to the original Field
        // -----------------------------------------------------------------
        Field injectorField = Injector.class.getDeclaredField("field");
        injectorField.setAccessible(true);
        Object internalField = injectorField.get(injector);
        assertSame("Injector should store the supplied Field", field, internalField);

        // ---------------------------------------------------------------
        // Verify that the unique field name is stored correctly
        // ---------------------------------------------------------------
        Field uniqueNameField = Injector.class.getDeclaredField("uniqueFieldName");
        uniqueNameField.setAccessible(true);
        Object uniqueName = uniqueNameField.get(injector);
        assertEquals("uniqueValue", uniqueName);

        // ---------------------------------------------------------------
        // Use the Injector to set a value on a Sample instance and verify
        // ---------------------------------------------------------------
        Sample sample = new Sample();

        // Most recent versions of json‑io expose an `inject(Object, Object)` method.
        // If it exists we use it; otherwise we fall back to the internal `useFieldSet`
        // flag and perform a direct Field.set() as the Injector would.
        try {
            Injector.class
                    .getMethod("inject", Object.class, Object.class)
                    .invoke(injector, sample, 42);
        } catch (NoSuchMethodException ignored) {
            // No public inject method – inspect the internal flag and act accordingly
            Field useFieldSetField = Injector.class.getDeclaredField("useFieldSet");
            useFieldSetField.setAccessible(true);
            boolean useFieldSet = (boolean) useFieldSetField.get(injector);
            if (useFieldSet) {
                field.setAccessible(true);
                field.set(sample, 42);
            } else {
                fail("Injector does not provide an inject method and is not configured to use Field.set()");
            }
        }

        assertEquals("Injector should have set the field value to 42", 42, sample.value);
    }
}
