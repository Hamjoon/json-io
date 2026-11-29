package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class IsMethodAccessorFactory_buildAccessor_1_SBTest {

    // Simple bean used only for reflection in the test
    private static class TestBean {
        private boolean active;   // primitive boolean – should get an "isActive" accessor
        private Boolean enabled;  // wrapper Boolean – should also get an "isEnabled" accessor
        private int count;        // non‑boolean – should return null
    }

    @Test
    public void testBuildAccessor() throws Exception {
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        // ---- Boolean primitive field -------------------------------------------------
        Field activeField = TestBean.class.getDeclaredField("active");
        Accessor activeAccessor = factory.buildAccessor(activeField,
                Collections.<Class<?>, Map<String, String>>emptyMap(),
                "active");

        assertNotNull("Accessor for primitive boolean field must not be null", activeAccessor);
        // Accessor does not expose a getMethod() – use the generic Member API instead
        assertEquals("Method name for primitive boolean field must be 'isActive'",
                "isActive", activeAccessor.getMember().getName());

        // ---- Boolean wrapper field ----------------------------------------------------
        Field enabledField = TestBean.class.getDeclaredField("enabled");
        Accessor enabledAccessor = factory.buildAccessor(enabledField,
                Collections.<Class<?>, Map<String, String>>emptyMap(),
                "enabled");

        assertNotNull("Accessor for Boolean wrapper field must not be null", enabledAccessor);
        assertEquals("Method name for Boolean wrapper field must be 'isEnabled'",
                "isEnabled", enabledAccessor.getMember().getName());

        // ---- Non‑boolean field --------------------------------------------------------
        Field countField = TestBean.class.getDeclaredField("count");
        Accessor countAccessor = factory.buildAccessor(countField,
                Collections.<Class<?>, Map<String, String>>emptyMap(),
                "count");

        assertNull("Accessor for non‑boolean field must be null", countAccessor);
    }
}
