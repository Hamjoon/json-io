package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#createMethodAccessor(Field, String, String)}.
 */
public class Accessor_createMethodAccessor_2_STest {

    // Simple bean used for the test
    public static class SampleBean {
        private String value;

        public SampleBean(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }

    @Test
    public void testCreateMethodAccessor() throws Exception {
        // Arrange – obtain the private field and the accessor that uses the getter/setter methods
        Field field = SampleBean.class.getDeclaredField("value");
        Accessor accessor = Accessor.createMethodAccessor(field, "getValue", "setValue");

        // Verify that an accessor was created
        assertNotNull("Accessor should not be null", accessor);

        // Act – read the initial value via the accessor
        SampleBean bean = new SampleBean("initial");
        Object readValue = accessor.getValue(bean);

        // Assert – the accessor should have used the getter and returned the correct value
        assertThat(readValue, Matchers.equalTo("initial"));

        // Act – write a new value via the accessor
        accessor.setValue(bean, "updated");

        // Assert – the underlying field should now hold the new value and the getter should reflect it
        assertThat(bean.getValue(), Matchers.equalTo("updated"));
    }
}
