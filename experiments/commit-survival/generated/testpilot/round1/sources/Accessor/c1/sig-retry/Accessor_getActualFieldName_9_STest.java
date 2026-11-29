package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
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
        // The Accessor constructor now expects: Field, MethodHandle, String name, String type, boolean isGetter, boolean isSetter
        Accessor fieldAccessor = new Accessor(field, null, "myField", null, false, false);
        assertEquals("myField", fieldAccessor.getActualFieldName());

        // ----- Getter method accessor -----
        Method getter = SampleBean.class.getDeclaredMethod("getMyField");
        MethodHandle getterHandle = MethodHandles.lookup().unreflect(getter);
        Accessor getterAccessor = new Accessor(null, getterHandle, "myField", null, true, false);
        assertEquals("myField", getterAccessor.getActualFieldName());

        // ----- Setter method accessor -----
        Method setter = SampleBean.class.getDeclaredMethod("setMyField", int.class);
        MethodHandle setterHandle = MethodHandles.lookup().unreflect(setter);
        Accessor setterAccessor = new Accessor(null, setterHandle, "myField", null, false, true);
        assertEquals("myField", setterAccessor.getActualFieldName());
    }
}
