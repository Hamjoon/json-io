package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.util.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class WriteOptionsBuilder_addPermanentExcludedField_4_STest {

    @Test
    public void testAddPermanentExcludedField() {
        // Simple bean with two public fields
        class TestBean {
            public String visible = "yes";
            public String secret = "no";
        }

        TestBean bean = new TestBean();

        // Serialize with the default options – the 'secret' field should be present
        String jsonBefore = JsonWriter.objectToJson(bean);
        assertThat("Before adding permanent exclude, JSON should contain the secret field",
                jsonBefore, Matchers.containsString("\"secret\""));

        // Register the field as permanently excluded
        WriteOptionsBuilder.addPermanentExcludedField(TestBean.class, "secret");

        // Serialize again – the 'secret' field must now be omitted
        String jsonAfter = JsonWriter.objectToJson(bean);
        assertThat("After adding permanent exclude, JSON should NOT contain the secret field",
                jsonAfter, Matchers.not(Matchers.containsString("\"secret\"")));

        // The other field must still be serialized
        assertThat("The visible field must still be present",
                jsonAfter, Matchers.containsString("\"visible\""));
    }
}
