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
        private String name;

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    @Test
    public void testCreateInjector() throws Exception {
        // Arrange – obtain the field that we want to inject into
        Field field = TestBean.class.getDeclaredField("name");

        // Provide a non‑standard name mapping so the factory can locate the setter method.
        // In this simple case the mapping is "name" -> "setName".
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        Map<String, String> beanMappings = new HashMap<>();
        beanMappings.put("name", "setName");
        nonStandardNames.put(TestBean.class, beanMappings);

        // Act – create the injector via the factory
        MethodInjectorFactory factory = new MethodInjectorFactory();
        Injector injector = factory.createInjector(field, nonStandardNames, "uniqueName");

        // Verify that the injector is not null and is of the expected type
        assertNotNull("Injector should be created", injector);

        // Use the injector to set a value on a bean instance
        TestBean bean = new TestBean();
        String expected = "hello world";
        injector.inject(bean, expected);

        // Assert – the bean's setter was invoked and the value was stored
        assertEquals("The bean's name should be set via the method injector", expected, bean.getName());
    }
}
