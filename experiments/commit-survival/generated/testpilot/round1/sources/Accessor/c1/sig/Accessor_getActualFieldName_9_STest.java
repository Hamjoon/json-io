package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getActualFieldName()}.
 */
public class Accessor_getActualFieldName_9_STest {

    // Simple bean used for reflection in the test
    private static class SampleBean {
        private int myField;

        public int getMyField() {
            return myField;
        }

        public void setMyField(int myField) {
            this.myField = myField;
        }
    }

    @Test
    public void testGetActualFieldName() throws Exception {
        // ----- Field accessor -----
        Field field = SampleBean.class.getDeclaredField("myField");
        Accessor fieldAccessor = new Accessor(field);
        assertEquals("myField", fieldAccessor.getActualFieldName());

        // ----- Getter method accessor -----
        Method getter = SampleBean.class.getDeclaredMethod("getMyField");
        Accessor getterAccessor = new Accessor(getter);
        assertEquals("myField", getterAccessor.getActualFieldName());

        // ----- Setter method accessor -----
        Method setter = SampleBean.class.getDeclaredMethod("setMyField", int.class);
        Accessor setterAccessor = new Accessor(setter);
        assertEquals("myField", setterAccessor.getActualFieldName());
    }
}
