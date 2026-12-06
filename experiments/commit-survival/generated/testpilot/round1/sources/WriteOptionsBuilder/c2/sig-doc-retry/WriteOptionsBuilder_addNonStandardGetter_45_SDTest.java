package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonStandardGetter_45_SDTest {

    // Simple bean with a non‑standard getter method
    public static class TestBean {
        private final String value = "hello";

        // Non‑standard getter (does not follow getValue() naming)
        public String customGet() {
            return value;
        }
    }

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange – create a builder and register the non‑standard accessor
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addNonStandardGetter(TestBean.class, "value", "customGet");

        // Act – build the WriteOptions and retrieve the method that represents the accessor
        WriteOptions options = builder.build();
        Method accessorMethod = options.getNonStandardGetter(TestBean.class, "value");

        // Assert – the accessor method should be present and correctly invoke the method
        assertNotNull("Accessor method should not be null after registration", accessorMethod);

        TestBean bean = new TestBean();
        Object result = accessorMethod.invoke(bean);
        assertEquals("Accessor should invoke customGet() and return the bean's value",
                     "hello", result);
    }
}
