package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class GetMethodAccessorFactory_buildAccessor_1_SBTest {

    // Simple bean used for the test
    public static class TestBean {
        private String value;

        public TestBean(String value) {
            this.value = value;
        }

        // standard getter
        public String getValue() {
            return value;
        }

        // non‑standard getter (used in the second part of the test)
        public String retrieveValue() {
            return value;
        }
    }

    @Test
    public void testBuildAccessor() throws Exception {
        // -----------------------------------------------------------------
        // 1) Verify that the factory creates an accessor that uses the
        //    conventional getter name when no non‑standard mapping is supplied.
        // -----------------------------------------------------------------
        Field field = TestBean.class.getDeclaredField("value");
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();
        Accessor accessorDefault = factory.buildAccessor(field, emptyMap, "uniqueDefault");

        TestBean bean = new TestBean("default");

        // The accessor should invoke TestBean.getValue()
        Method getMethod = accessorDefault.getClass().getMethod("get", Object.class);
        Object resultDefault = getMethod.invoke(accessorDefault, bean);
        assertEquals("default", resultDefault);

        // -----------------------------------------------------------------
        // 2) Verify that the factory respects a non‑standard getter mapping.
        // -----------------------------------------------------------------
        Map<Class<?>, Map<String, String>> nonStandard = new HashMap<>();
        Map<String, String> beanMap = new HashMap<>();
        beanMap.put("value", "retrieveValue");          // map field "value" -> method "retrieveValue"
        nonStandard.put(TestBean.class, beanMap);

        Accessor accessorCustom = factory.buildAccessor(field, nonStandard, "uniqueCustom");

        TestBean bean2 = new TestBean("custom");
        // The accessor should invoke TestBean.retrieveValue()
        Object resultCustom = getMethod.invoke(accessorCustom, bean2);
        assertEquals("custom", resultCustom);
    }
}
