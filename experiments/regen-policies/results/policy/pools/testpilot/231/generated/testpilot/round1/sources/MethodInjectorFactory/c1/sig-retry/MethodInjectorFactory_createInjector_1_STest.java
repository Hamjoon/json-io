package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactory_createInjector_1_STest {

    @Test
    public void testCreateInjector() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Simple bean with a setter method that the injector should call.
        class Bean {
            private String value;

            public void setValue(String v) {
                this.value = v;
            }

            public String getValue() {
                return value;
            }
        }

        // The field that the MethodInjectorFactory will use to locate the setter.
        Field field = Bean.class.getDeclaredField("value");

        // The factory under test.
        MethodInjectorFactory factory = new MethodInjectorFactory();

        // Non‑standard name map – not needed for this simple case.
        Map<Class<?>, Map<String, String>> nonStandardNames = Collections.emptyMap();

        // The unique name that the factory expects – for a standard bean this is the
        // *field* name, not the setter name. The factory will derive the setter name
        // ("set" + capitalized field name) internally.
        String uniqueName = "value";

        // ----- Act -----------------------------------------------------------
        Injector injector = factory.createInjector(field, nonStandardNames, uniqueName);

        // ----- Assert --------------------------------------------------------
        assertNotNull("Injector should not be null", injector);

        // Verify that the injector actually sets the value via the setter.
        Bean bean = new Bean();
        injector.inject(bean, "expectedValue");
        assertEquals("Bean's value should be set by the injector", "expectedValue", bean.getValue());
    }
}
