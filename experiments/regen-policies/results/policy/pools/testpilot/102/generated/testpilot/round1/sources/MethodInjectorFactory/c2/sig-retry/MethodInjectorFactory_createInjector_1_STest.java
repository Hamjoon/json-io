package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactory_createInjector_1_STest {

    // Simple bean used for the test
    public static class TestBean {
        private String value;
        private String altValue;

        public void setValue(String value) {
            this.value = value;
        }

        public void setAltValue(String altValue) {
            this.altValue = altValue;
        }

        public String getValue() {
            return value;
        }

        public String getAltValue() {
            return altValue;
        }
    }

    @Test
    public void testCreateInjector() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that the injector created for a normal setter works.
        // -----------------------------------------------------------------
        Field valueField = TestBean.class.getDeclaredField("value");

        // Pass a null map to indicate “no custom name mappings”.  The factory
        // treats a null map as “use the default naming convention”.
        Map<Class<?>, Map<String, String>> noCustomNames = null;

        MethodInjectorFactory factory = new MethodInjectorFactory();
        Injector injector = factory.createInjector(valueField, noCustomNames, "value");
        assertNotNull("Injector should not be null for the default setter", injector);

        TestBean bean = new TestBean();
        injector.inject(bean, "normal");

        assertEquals("The normal setter should have been invoked", "normal", bean.getValue());

        // -----------------------------------------------------------------
        // 2. Verify that a non‑standard name mapping is honoured.
        // -----------------------------------------------------------------
        // Build a map that tells the factory to use the method name "setAltValue"
        // instead of the default "setValue" for the field "value".
        Map<String, String> nameMap = new HashMap<>();
        nameMap.put("value", "setAltValue");
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        nonStandardNames.put(TestBean.class, nameMap);

        Injector altInjector = factory.createInjector(valueField, nonStandardNames, "value");
        assertNotNull("Injector should not be null when a custom method name is supplied", altInjector);

        TestBean altBean = new TestBean();
        altInjector.inject(altBean, "alternative");

        // The normal field should stay null because the alternative setter does not touch it.
        assertNull("The normal field should remain untouched", altBean.getValue());
        // The alternative field should contain the injected value.
        assertEquals("The alternative setter should have been invoked", "alternative", altBean.getAltValue());
    }
}
