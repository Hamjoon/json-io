package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#retrieve(Object)}.
 */
public class Accessor_retrieve_3_STest {

    // Simple bean used for reflection tests
    private static class TestBean {
        private String value;

        public TestBean(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testRetrieve() throws Exception {
        // Arrange – create a bean instance
        TestBean bean = new TestBean("hello");

        // ---- Test field based accessor ----
        Field field = TestBean.class.getDeclaredField("value");
        Accessor fieldAccessor = new Accessor(field);
        Object fieldResult = fieldAccessor.retrieve(bean);
        assertEquals("Field accessor should return the field value", "hello", fieldResult);

        // ---- Test method based accessor ----
        Method getter = TestBean.class.getDeclaredMethod("getValue");
        Accessor methodAccessor = new Accessor(getter);
        Object methodResult = methodAccessor.retrieve(bean);
        assertEquals("Method accessor should return the getter value", "hello", methodResult);
    }
}
