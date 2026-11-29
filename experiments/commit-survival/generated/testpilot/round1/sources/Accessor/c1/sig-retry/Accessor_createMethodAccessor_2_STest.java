package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Accessor_createMethodAccessor_2_STest {

    // Simple bean used for the test
    public static class TestBean {
        private String name;

        public TestBean() {}

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    @Test
    public void testCreateMethodAccessor() throws Exception {
        // Arrange – create a bean and initialise the field via the setter
        TestBean bean = new TestBean();
        bean.setName("Bob");

        // Obtain the private field that backs the property
        Field field = TestBean.class.getDeclaredField("name");

        // Act – create an Accessor that uses the getter method "getName"
        Accessor accessor = Accessor.createMethodAccessor(field, "getName", "name");
        assertNotNull("Accessor should be created", accessor);

        // Use reflection to invoke the accessor's get method (the exact signature may vary)
        Method getMethod = accessor.getClass().getMethod("get", Object.class);
        Object readValue = getMethod.invoke(accessor, bean);
        assertEquals("Accessor should return the value via getName()", "Bob", readValue);

        // Use reflection to invoke the accessor's set method (the exact signature may vary)
        Method setMethod = accessor.getClass().getMethod("set", Object.class, Object.class);
        setMethod.invoke(accessor, bean, "Alice");
        assertEquals("Setter invoked via accessor should change the bean's state", "Alice", bean.getName());
    }
}
