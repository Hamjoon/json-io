package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class IsMethodAccessorFactory_buildAccessor_1_STest {

    // Simple bean with a boolean field accessed via an "is" getter
    public static class TestBean {
        private boolean active;

        public TestBean(boolean active) {
            this.active = active;
        }

        public boolean isActive() {
            return active;
        }
    }

    @Test
    public void testBuildAccessor() throws Exception {
        // Arrange: obtain the Field object for the boolean field
        Field field = TestBean.class.getDeclaredField("active");

        // No non‑standard getters are supplied for this test
        Map<Class<?>, Map<String, String>> nonStandardGetters = Collections.emptyMap();

        // Act: build the accessor using the factory under test
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, "active");

        // Assert: accessor is created and correctly reads the value via the "is" method
        assertNotNull("Accessor should not be null", accessor);

        TestBean beanTrue = new TestBean(true);
        TestBean beanFalse = new TestBean(false);

        // The Accessor#get method expects an Object argument; cast the bean explicitly.
        Object valueTrue = accessor.get((Object) beanTrue);
        Object valueFalse = accessor.get((Object) beanFalse);

        assertEquals("Accessor should return Boolean.TRUE for true field value",
                     Boolean.TRUE, valueTrue);
        assertEquals("Accessor should return Boolean.FALSE for false field value",
                     Boolean.FALSE, valueFalse);
    }
}
