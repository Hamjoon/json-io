package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactory_createInjector_1_STest {

    /**
     * Simple POJO used for the test.  Declared as a static nested class so that it is
     * visible to reflection utilities used by {@link MethodInjectorFactory}.
     */
    static class TestPojo {
        private String value;

        public void setValue(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testCreateInjector() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Obtain the Field object for the private field.
        Field field = TestPojo.class.getDeclaredField("value");

        // The factory under test.
        MethodInjectorFactory factory = new MethodInjectorFactory();

        // Provide a non‑standard name mapping so the factory can locate the setter.
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        Map<String, String> nameMap = new HashMap<>();
        nameMap.put("value", "setValue");               // field -> setter
        nonStandardNames.put(TestPojo.class, nameMap);

        // Unique name – any non‑null string is acceptable.
        String uniqueName = "testUnique";

        // ----- Act -----------------------------------------------------------
        Injector injector = factory.createInjector(field, nonStandardNames, uniqueName);

        // ----- Assert --------------------------------------------------------
        assertNotNull("Injector should not be null", injector);

        // Use the injector to set a value on a fresh instance.
        TestPojo pojo = new TestPojo();
        String expected = "injectedValue";

        // The Injector interface defines a single method: void inject(Object target, Object value)
        injector.inject(pojo, expected);

        // Verify that the setter was invoked and the field now holds the expected value.
        assertEquals("The injected value should be set via the setter", expected, pojo.getValue());
    }
}
