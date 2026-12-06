package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class IsMethodAccessorFactory_buildAccessor_1_SBTest {

    // Simple bean used for the test
    public static class TestBean {
        private boolean active;
        private int count;

        public boolean isActive() {
            return active;
        }

        public int getCount() {
            return count;
        }
    }

    @Test
    public void testBuildAccessor() throws Exception {
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        // ----- Boolean field (should produce an Accessor) -----
        Field booleanField = TestBean.class.getDeclaredField("active");
        Accessor booleanAccessor = factory.buildAccessor(booleanField,
                Collections.<Class<?>, Map<String, String>>emptyMap(),
                "uniqueBoolean");
        assertNotNull("Accessor should be created for boolean field", booleanAccessor);

        // ----- Non‑boolean field (should return null) -----
        Field intField = TestBean.class.getDeclaredField("count");
        Accessor intAccessor = factory.buildAccessor(intField,
                Collections.<Class<?>, Map<String, String>>emptyMap(),
                "uniqueInt");
        assertNull("Accessor should be null for non‑boolean field", intAccessor);
    }
}
