package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.AccessorFactory;   // corrected import – use the concrete class
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentNonStandardGetter(Class, String, String)}.
 */
public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_STest {

    /**
     * Verify that a permanent non‑standard getter can be registered and later retrieved via
     * {@link AccessorFactory}. The accessor should invoke the supplied method name and return its
     * value.
     */
    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // ----------------------------------------------------------------------
        // 1. Define a simple test class with a method that will act as a getter.
        // ----------------------------------------------------------------------
        class TestClass {
            // No field named "custom" – we will map the logical field name "custom"
            // to this method.
            public String getValue() {
                return "hello-world";
            }
        }

        // ----------------------------------------------------------------------
        // 2. Ensure that before registration there is no accessor for the logical
        //    field name "custom".
        // ----------------------------------------------------------------------
        Accessor preAccessor = AccessorFactory.getAccessor(TestClass.class, "custom");
        assertNull("Accessor should be null before registration", preAccessor);

        // ----------------------------------------------------------------------
        // 3. Register the non‑standard getter.
        // ----------------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonStandardGetter(TestClass.class, "custom", "getValue");

        // ----------------------------------------------------------------------
        // 4. Retrieve the accessor for the logical field name "custom".
        // ----------------------------------------------------------------------
        Accessor accessor = AccessorFactory.getAccessor(TestClass.class, "custom");
        assertNotNull("Accessor should be present after registration", accessor);

        // ----------------------------------------------------------------------
        // 5. Verify that the accessor invokes the correct method and returns the
        //    expected value.
        // ----------------------------------------------------------------------
        TestClass instance = new TestClass();
        Object value = accessor.get(instance);   // Accessor#get(Object) returns the property value
        assertEquals("hello-world", value);
    }
}
