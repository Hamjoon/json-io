package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Method;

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
        Accessor accessor = AccessorFactory.getInstance().getAccessor(TestBean.class, "value");
        assertNotNull("Accessor should not be null after registration", accessor);

        // The Accessor API now exposes the getter via getGetterMethod()
        Method getter = accessor.getGetterMethod();
        assertNotNull("Getter method should be resolved", getter);

        // Verify that the getter method name matches the one we registered
        assertEquals("fetchValue", getter.getName());
    }
}
