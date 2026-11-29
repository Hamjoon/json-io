package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactory_createInjector_1_SDTest {

    /**
     * Simple bean used for the test. It contains two fields with different setter method names.
     */
    public static class TestBean {
        private String foo;
        private String bar;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        // non‑standard setter name for field "bar"
        public void customSetBar(String bar) {
            this.bar = bar;
        }

        public String getFoo() {
            return foo;
        }

        public String getBar() {
            return bar;
        }
    }

    @Test
    public void testCreateInjector() throws Exception {
        // ----- arrange ---------------------------------------------------------
        // obtain the fields we want injectors for
        Field fooField = TestBean.class.getDeclaredField("foo");
        Field barField = TestBean.class.getDeclaredField("bar");

        // build a non‑standard name map that maps the "bar" field to the custom setter
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        Map<String, String> beanMappings = new HashMap<>();
        beanMappings.put("bar", "customSetBar");   // custom method name for field "bar"
        nonStandardNames.put(TestBean.class, beanMappings);

        // factory under test
        MethodInjectorFactory factory = new MethodInjectorFactory();

        // create injectors for both fields
        Injector fooInjector = factory.createInjector(fooField, nonStandardNames, "uniqueFoo");
        Injector barInjector = factory.createInjector(barField, nonStandardNames, "uniqueBar");

        TestBean bean = new TestBean();

        // ----- act -------------------------------------------------------------
        fooInjector.inject(bean, "fooValue");
        barInjector.inject(bean, "barValue");

        // ----- assert -----------------------------------------------------------
        // default setter (setFoo) should have been used for the "foo" field
        assertEquals("fooValue", bean.getFoo());

        // custom setter (customSetBar) should have been used for the "bar" field
        assertEquals("barValue", bean.getBar());
    }
}
