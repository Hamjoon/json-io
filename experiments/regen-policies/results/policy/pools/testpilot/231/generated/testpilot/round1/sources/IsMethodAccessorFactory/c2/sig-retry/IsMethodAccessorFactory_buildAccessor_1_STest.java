package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

/**
 * Test for {@link IsMethodAccessorFactory#buildAccessor(java.lang.reflect.Field, java.util.Map, String)}.
 */
public class IsMethodAccessorFactory_buildAccessor_1_STest {

    // Simple bean with a boolean field and a conventional "is" getter.
    public static class SampleBean {
        private boolean active;

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }
    }

    @Test
    public void testBuildAccessor() throws Exception {
        // Arrange: obtain the field and create the factory.
        Field field = SampleBean.class.getDeclaredField("active");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        // No non‑standard getters for this test.
        Map<Class<?>, Map<String, String>> nonStandardGetters = Collections.emptyMap();

        // Act: build the accessor.
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, "active");

        // Assert: accessor is not null and correctly reads the value via the "is" method.
        assertNotNull("Accessor should not be null", accessor);

        SampleBean bean = new SampleBean();

        // Initially false (default boolean value).
        Object initial = accessor.getClass()
                                 .getMethod("get", Object.class)
                                 .invoke(accessor, bean);
        assertThat(initial, Matchers.is(false));

        // Change the value using the bean's setter.
        bean.setActive(true);

        // Accessor should now return true via the isActive() method.
        Object afterChange = accessor.getClass()
                                     .getMethod("get", Object.class)
                                     .invoke(accessor, bean);
        assertThat(afterChange, Matchers.is(true));
    }
}
