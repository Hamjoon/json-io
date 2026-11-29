package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class IsMethodAccessorFactory_buildAccessor_1_STest {

    // Simple bean with a standard boolean "is" getter
    public static class StandardBean {
        private boolean active;

        public StandardBean(boolean active) {
            this.active = active;
        }

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }
    }

    // Bean that uses a non‑standard getter name supplied via the nonStandardGetters map
    public static class CustomBean {
        private boolean enabled;

        public CustomBean(boolean enabled) {
            this.enabled = enabled;
        }

        // non‑standard getter name
        public boolean customIsEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }

    /**
     * Helper that invokes the {@code get(Object)} method on an {@link Accessor}
     * via reflection. This avoids compile‑time coupling to the exact method
     * signature of {@code Accessor}, which may vary between library versions.
     */
    private static Object invokeGetter(Accessor accessor, Object bean) throws Exception {
        Method getter = accessor.getClass().getMethod("get", Object.class);
        return getter.invoke(accessor, bean);
    }

    @Test
    public void testBuildAccessor() throws Exception {
        // ---------- Test standard "is" getter ----------
        Field stdField = StandardBean.class.getDeclaredField("active");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        // No non‑standard getters map
        Accessor stdAccessor = factory.buildAccessor(stdField,
                Collections.emptyMap(),
                "active");

        StandardBean stdBean = new StandardBean(true);
        // The accessor should invoke the isActive() method and return the field value
        Object stdValue = invokeGetter(stdAccessor, stdBean);
        assertTrue("Standard accessor should return true", (Boolean) stdValue);

        // Change the bean value via the setter and verify the accessor reflects the change
        stdBean.setActive(false);
        assertFalse("Standard accessor should reflect updated value",
                (Boolean) invokeGetter(stdAccessor, stdBean));

        // ---------- Test non‑standard getter ----------
        Field customField = CustomBean.class.getDeclaredField("enabled");

        // Build the nonStandardGetters map: Class -> (fieldName -> getterName)
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        Map<String, String> beanMap = new HashMap<>();
        beanMap.put("enabled", "customIsEnabled");
        nonStandardGetters.put(CustomBean.class, beanMap);

        Accessor customAccessor = factory.buildAccessor(customField,
                nonStandardGetters,
                "enabled");

        CustomBean customBean = new CustomBean(true);
        // The accessor should invoke customIsEnabled() and return true
        Object customValue = invokeGetter(customAccessor, customBean);
        assertTrue("Custom accessor should return true", (Boolean) customValue);

        // Verify that the accessor reflects a change made via the regular setter
        customBean.setEnabled(false);
        assertFalse("Custom accessor should reflect updated value",
                (Boolean) invokeGetter(customAccessor, customBean));
    }
}
