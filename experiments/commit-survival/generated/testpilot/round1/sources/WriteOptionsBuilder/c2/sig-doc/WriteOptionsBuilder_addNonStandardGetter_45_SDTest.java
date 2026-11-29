package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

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
    public void testAddNonStandardGetter() {
        // Arrange – create a builder and register the non‑standard accessor
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addNonStandardGetter(TestBean.class, "value", "customGet");

        // Act – build the WriteOptions and retrieve the accessor
        WriteOptions options = builder.build();
        Accessor accessor = options.getNonStandardGetter(TestBean.class, "value");

        // Assert – the accessor should be present and correctly invoke the method
        assertNotNull("Accessor should not be null after registration", accessor);

        TestBean bean = new TestBean();
        Object result = accessor.get(bean);
        assertEquals("Accessor should invoke customGet() and return the bean's value",
                     "hello", result);
    }
}
