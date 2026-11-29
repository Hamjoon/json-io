package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Injector_create_2_STest {

    /**
     * Simple POJO used for injection tests. Declared as a static nested class so that
     * reflection can reliably locate its members (especially the public setter) without
     * the complications that arise from local classes defined inside a test method.
     */
    public static class Dummy {
        private String value;

        public void setValue(String v) {
            this.value = v;
        }

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testCreate() throws Exception {
        // ----- Obtain the field to be injected -----
        Field field = Dummy.class.getDeclaredField("value");
        assertNotNull("Field should be found", field);

        // ----- 1) Injector that uses a setter method -----
        // The method name must match exactly the public setter defined in Dummy.
        Injector methodInjector = Injector.create(field, "setValue", "value");
        assertNotNull("Injector created with method should not be null", methodInjector);

        Dummy targetWithMethod = new Dummy();
        methodInjector.inject(targetWithMethod, "viaMethod");
        assertEquals("Value should be set via setter method", "viaMethod", targetWithMethod.getValue());

        // ----- 2) Injector that writes directly to the field (no method) -----
        Injector fieldInjector = Injector.create(field, null, "value");
        assertNotNull("Injector created for direct field access should not be null", fieldInjector);

        Dummy targetWithField = new Dummy();
        fieldInjector.inject(targetWithField, "directField");

        // Because the field is private we read it via reflection to verify the injection.
        field.setAccessible(true);
        Object injectedValue = field.get(targetWithField);
        assertEquals("Value should be set directly on the field", "directField", injectedValue);
    }
}
