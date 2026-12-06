package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class GetMethodAccessorFactory_buildAccessor_1_SBTest {

    /**
     * Verify that {@link GetMethodAccessorFactory#buildAccessor(java.lang.reflect.Field, java.util.Map, String)}
     * creates an accessor that uses the standard getter name when no non‑standard mapping is supplied,
     * and that it uses the supplied non‑standard getter name when a mapping is present.
     */
    @Test
    public void testBuildAccessor() throws Exception {
        // -----------------------------------------------------------------
        // Test data class – two getters for the same field "value"
        // -----------------------------------------------------------------
        class TestBean {
            private int value;

            TestBean(int v) { this.value = v; }

            // standard getter
            public int getValue() {
                return value;
            }

            // non‑standard getter (returns double the stored value)
            public int customGetter() {
                return value * 2;
            }
        }

        // -----------------------------------------------------------------
        // Common objects used for both sub‑tests
        // -----------------------------------------------------------------
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();
        Field field = TestBean.class.getDeclaredField("value");
        TestBean bean = new TestBean(7); // value = 7

        // -----------------------------------------------------------------
        // 1) No non‑standard getter mapping – should use the standard getter
        // -----------------------------------------------------------------
        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();
        Accessor standardAccessor = factory.buildAccessor(field, emptyMap, "value");

        // The accessor should invoke getValue() and therefore return the raw value (7)
        Object standardResult = invokeGet(standardAccessor, bean);
        assertEquals("Standard accessor should call the default getter (getValue)",
                7, standardResult);

        // -----------------------------------------------------------------
        // 2) Provide a non‑standard getter mapping – should use the custom getter
        // -----------------------------------------------------------------
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("value", "customGetter");               // map field -> custom method name
        Map<Class<?>, Map<String, String>> customMap = new HashMap<>();
        customMap.put(TestBean.class, fieldMap);

        Accessor customAccessor = factory.buildAccessor(field, customMap, "value");

        // The accessor should invoke customGetter() and therefore return double the value (14)
        Object customResult = invokeGet(customAccessor, bean);
        assertEquals("Custom accessor should call the mapped getter (customGetter)",
                14, customResult);
    }

    /**
     * Helper that invokes the {@code get(Object)} method on an {@link Accessor}
     * via reflection. This avoids compile‑time coupling to the exact signature
     * of {@code Accessor#get}, which may vary between library versions.
     */
    private static Object invokeGet(Accessor accessor, Object target) throws Exception {
        Method m = accessor.getClass().getMethod("get", Object.class);
        return m.invoke(accessor, target);
    }
}
