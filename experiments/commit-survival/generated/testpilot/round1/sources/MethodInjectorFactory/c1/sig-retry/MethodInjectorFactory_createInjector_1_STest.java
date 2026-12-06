package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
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
        // Arrange – obtain the setter method we want to inject into
        Method setter = TestBean.class.getMethod("setName", String.class);

        // The factory under test
        MethodInjectorFactory factory = new MethodInjectorFactory();

        // non‑standard names map – empty for this test
        Map<Class<?>, Map<String, String>> nonStandardNames = Collections.emptyMap();

        // Act – create the injector
        Injector injector = factory.createInjector(setter, nonStandardNames, "uniqueName");

        // Verify that an injector was created
        assertNotNull("Injector should not be null", injector);

        // Use the injector to set a value on a bean instance
        TestBean bean = new TestBean();
        String expected = "hello world";
        injector.inject(bean, expected);

        // Assert that the setter was invoked and the field now holds the expected value
        assertEquals("The bean's name should be set via the injector", expected, bean.getName());
    }
}
