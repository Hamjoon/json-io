package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_7_STest {

    @Test
    public void testAddPermanentNonStandardGetter() {
        // Simple bean with a standard getter and a non‑standard getter
        class TestBean {
            private String value = "hello";

            public String getValue() {
                return value;
            }

            // non‑standard getter that we will register
            public String fetchValue() {
                return value;
            }
        }

        // Register the non‑standard getter as the permanent accessor for the field "value"
        WriteOptionsBuilder.addPermanentNonStandardGetter(TestBean.class, "value", "fetchValue");

        // Retrieve the accessor that json‑io will use for the field "value"
        Accessor accessor = AccessorFactory.getAccessor(TestBean.class, "value");
        assertNotNull("Accessor should not be null after registration", accessor);
        assertNotNull("Getter method should be resolved", accessor.getGetter());

        // Verify that the getter method name matches the one we registered
        assertEquals("fetchValue", accessor.getGetter().getName());
    }
}
