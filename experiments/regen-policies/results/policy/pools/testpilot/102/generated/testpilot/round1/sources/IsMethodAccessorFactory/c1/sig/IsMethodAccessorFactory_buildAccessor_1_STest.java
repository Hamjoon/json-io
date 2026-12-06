package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class IsMethodAccessorFactory_buildAccessor_1_STest {

    // Simple bean with a standard boolean "is" getter
    public static class StandardBean {
        private boolean active = true;

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }
    }

    // Bean that uses a non‑standard getter name supplied via the nonStandardGetters map
    public static class NonStandardBean {
        private boolean enabled = false;

        public boolean customEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }

    @Test
    public void testBuildAccessor() throws Exception {
        // ----------- 1. Standard "is" getter -----------
        Field stdField = StandardBean.class.getDeclaredField("active");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        // No non‑standard getters supplied
        Accessor stdAccessor = factory.buildAccessor(stdField,
                                                     Collections.emptyMap(),
                                                     "active");

        assertNotNull("Accessor should be created for standard boolean 'is' getter", stdAccessor);

        StandardBean stdInstance = new StandardBean();
        Object stdValue = stdAccessor.get(stdInstance);
        assertEquals("Accessor should return the value from isActive()", Boolean.TRUE, stdValue);

        // ----------- 2. Non‑standard getter supplied via map -----------
        Field nsField = NonStandardBean.class.getDeclaredField("enabled");

        // Build the non‑standard getters map: Class -> (fieldName -> getterMethodName)
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        Map<String, String> beanMap = new HashMap<>();
        beanMap.put("enabled", "customEnabled"); // tell the factory to use customEnabled()
        nonStandardGetters.put(NonStandardBean.class, beanMap);

        Accessor nsAccessor = factory.buildAccessor(nsField,
                                                    nonStandardGetters,
                                                    "enabled");

        assertNotNull("Accessor should be created when a non‑standard getter is supplied", nsAccessor);

        NonStandardBean nsInstance = new NonStandardBean();
        Object nsValue = nsAccessor.get(nsInstance);
        assertEquals("Accessor should invoke the customEnabled() method", Boolean.FALSE, nsValue);
    }
}
