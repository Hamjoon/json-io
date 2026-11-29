package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class IsMethodAccessorFactory_buildAccessor_1_STest {

    // Simple bean with a boolean field and an "is" getter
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
        // Arrange: obtain the Field object for the private boolean field
        Field field = TestBean.class.getDeclaredField("active");

        // The map of non‑standard getters is empty for this test
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();

        // Act: build the accessor using the IsMethodAccessorFactory
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, "active");

        // Verify that an accessor was created
        assertNotNull("Accessor should not be null", accessor);

        // Create a bean instance with the field set to true
        TestBean beanTrue = new TestBean(true);
        // Use the accessor to read the value – it should invoke the isActive() method
        Object valueTrue = accessor.get((Object) beanTrue);
        assertTrue("Accessor should return true for bean with active=true", (Boolean) valueTrue);

        // Create a bean instance with the field set to false
        TestBean beanFalse = new TestBean(false);
        Object valueFalse = accessor.get((Object) beanFalse);
        assertFalse("Accessor should return false for bean with active=false", (Boolean) valueFalse);
    }
}
