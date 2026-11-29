package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactory_createInjector_1_STest {

    @Test
    public void testCreateInjector() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Simple POJO with a private field and a public setter/getter pair.
        class TestPojo {
            private String value;

            public void setValue(String value) {
                this.value = value;
            }

            public String getValue() {
                return value;
            }
        }

        // Obtain the Field object for the private field.
        Field field = TestPojo.class.getDeclaredField("value");

        // The factory under test.
        MethodInjectorFactory factory = new MethodInjectorFactory();

        // nonStandardNames map – provide an explicit mapping for the private field
        // to its setter method name. This ensures the factory can locate the method.
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        Map<String, String> pojoMappings = new HashMap<>();
        pojoMappings.put("value", "setValue");          // field -> setter
        nonStandardNames.put(TestPojo.class, pojoMappings);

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
