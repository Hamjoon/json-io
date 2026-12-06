package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import java.lang.reflect.Field;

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

        // Assert – the accessor must not be null
        assertNotNull("Accessor should be created", accessor);

        // Use the accessor to read the value – it should invoke getName()
        Object readValue = accessor.get(bean);
        assertEquals("Accessor should return the value via getName()", "Bob", readValue);

        // Use the accessor to write a new value – it should invoke setName()
        accessor.set(bean, "Alice");
        assertEquals("Setter invoked via accessor should change the bean's state", "Alice", bean.getName());
    }
}
