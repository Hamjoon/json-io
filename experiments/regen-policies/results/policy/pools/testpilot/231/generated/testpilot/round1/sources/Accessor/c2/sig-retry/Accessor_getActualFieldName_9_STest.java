package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import static org.junit.Assert.*;

public class Accessor_getActualFieldName_9_STest {

    // Simple bean used for the test – contains a field and its getter/setter.
    static class TestBean {
        private String myField;

        public String getMyField() {
            return myField;
        }

        public void setMyField(String myField) {
            this.myField = myField;
        }
    }

    /**
     * The current {@link Accessor} API provides a three‑argument factory method:
     * <pre>
     *     Accessor.getAccessor(Class&lt;?&gt; clazz, String name, boolean isMethod)
     * </pre>
     * where {@code isMethod} indicates whether {@code name} refers to a method
     * (getter/setter) or a direct field.  The original test used the older
     * two‑argument version, which no longer exists, causing compilation failures.
     *
     * This test has been updated to use the correct factory method while keeping
     * the original intent – verifying that {@link Accessor#getActualFieldName()}
     * returns the underlying property name for fields, getters and setters.
     */
    @Test
    public void testGetActualFieldName() throws Exception {
        // ----- Field accessor -------------------------------------------------
        Accessor fieldAccessor = Accessor.getAccessor(TestBean.class, "myField", false);
        assertNotNull("Field accessor should not be null", fieldAccessor);
        assertEquals("Actual field name for a direct field accessor must be the field name",
                     "myField", fieldAccessor.getActualFieldName());

        // ----- Getter method accessor -----------------------------------------
        Accessor getterAccessor = Accessor.getAccessor(TestBean.class, "getMyField", true);
        assertNotNull("Getter accessor should not be null", getterAccessor);
        assertEquals("Actual field name derived from a getter must be the property name",
                     "myField", getterAccessor.getActualFieldName());

        // ----- Setter method accessor -----------------------------------------
        Accessor setterAccessor = Accessor.getAccessor(TestBean.class, "setMyField", true);
        assertNotNull("Setter accessor should not be null", setterAccessor);
        assertEquals("Actual field name derived from a setter must be the property name",
                     "myField", setterAccessor.getActualFieldName());
    }
}
