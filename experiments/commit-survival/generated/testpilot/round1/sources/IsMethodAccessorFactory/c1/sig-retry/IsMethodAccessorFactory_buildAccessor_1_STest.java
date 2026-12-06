package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class IsMethodAccessorFactory_buildAccessor_1_STest {

    // Simple bean used for the test – a boolean field with a conventional “is” getter.
    public static class TestBean {
        private boolean active;

        public TestBean(boolean active) {
            this.active = active;
        }

        public boolean isActive() {
            return active;
        }

        // Not required for this test but present to avoid accidental reflection issues.
        public void setActive(boolean active) {
            this.active = active;
        }
    }

    @Test
    public void testBuildAccessor() throws Exception {
        // Arrange – create a bean instance and obtain the Field object for the boolean field.
        TestBean beanTrue = new TestBean(true);
        Field field = TestBean.class.getDeclaredField("active");

        // The factory expects a map of non‑standard getters; for this test we supply an empty map.
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();

        // Act – build the accessor using the IsMethodAccessorFactory.
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, "active");

        // Assert – the accessor should invoke the “isActive” method and return the correct value.
        assertNotNull("Accessor should not be null", accessor);
        Object value = accessor.get((Object) beanTrue);
        assertTrue("Accessor should return a Boolean true for an active bean", Boolean.TRUE.equals(value));

        // Also verify that the accessor works for a false value.
        TestBean beanFalse = new TestBean(false);
        Object falseValue = accessor.get((Object) beanFalse);
        assertTrue("Accessor should return a Boolean false for an inactive bean", Boolean.FALSE.equals(falseValue));
    }
}
