package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class GetMethodAccessorFactory_buildAccessor_1_STest {

    // Simple POJO used for the test
    public static class TestBean {
        private String value;
        private String alt;

        public TestBean(String value, String alt) {
            this.value = value;
            this.alt = alt;
        }

        public String getValue() {
            return value;
        }

        // non‑standard getter name for 'alt' field
        public String fetchAlt() {
            return alt;
        }
    }

    @Test
    public void testBuildAccessor() throws Exception {
        // -----------------------------------------------------------------
        // 1. Standard getter (getValue) – verify that the accessor uses it.
        // -----------------------------------------------------------------
        Field valueField = TestBean.class.getDeclaredField("value");
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        // No non‑standard getters supplied
        Map<Class<?>, Map<String, String>> nonStandardGetters = Collections.emptyMap();

        Accessor valueAccessor = factory.buildAccessor(valueField, nonStandardGetters, "value");
        assertNotNull("Accessor for standard getter should not be null", valueAccessor);

        TestBean bean = new TestBean("standard", "ignored");
        // Cast to Object to match the Accessor#get signature (which expects Object)
        Object retrieved = valueAccessor.get((Object) bean);
        assertEquals("Accessor should invoke getValue()", "standard", retrieved);

        // -----------------------------------------------------------------
        // 2. Non‑standard getter (fetchAlt) – verify that the accessor respects the map.
        // -----------------------------------------------------------------
        Field altField = TestBean.class.getDeclaredField("alt");

        // Build the map: for TestBean class, map field name "alt" -> method name "fetchAlt"
        Map<String, String> beanMap = new HashMap<>();
        beanMap.put("alt", "fetchAlt");
        Map<Class<?>, Map<String, String>> customMap = new HashMap<>();
        customMap.put(TestBean.class, beanMap);

        Accessor altAccessor = factory.buildAccessor(altField, customMap, "alt");
        assertNotNull("Accessor for non‑standard getter should not be null", altAccessor);

        Object altRetrieved = altAccessor.get((Object) bean);
        assertEquals("Accessor should invoke fetchAlt()", "ignored", altRetrieved);
    }
}
