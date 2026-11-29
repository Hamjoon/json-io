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

    @Test
    public void testGetActualFieldName() throws Exception {
        // ----- Field accessor -------------------------------------------------
        Accessor fieldAccessor = Accessor.getAccessor(TestBean.class, "myField");
        assertNotNull("Field accessor should not be null", fieldAccessor);
        assertEquals("Actual field name for a direct field accessor must be the field name",
                     "myField", fieldAccessor.getActualFieldName());

        // ----- Getter method accessor -----------------------------------------
        Accessor getterAccessor = Accessor.getAccessor(TestBean.class, "getMyField");
        assertNotNull("Getter accessor should not be null", getterAccessor);
        assertEquals("Actual field name derived from a getter must be the property name",
                     "myField", getterAccessor.getActualFieldName());

        // ----- Setter method accessor -----------------------------------------
        Accessor setterAccessor = Accessor.getAccessor(TestBean.class, "setMyField");
        assertNotNull("Setter accessor should not be null", setterAccessor);
        assertEquals("Actual field name derived from a setter must be the property name",
                     "myField", setterAccessor.getActualFieldName());
    }
}
