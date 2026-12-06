package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.util.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentExcludedField(Class, String)}.
 */
public class WriteOptionsBuilder_addPermanentExcludedField_4_STest {

    // Simple bean used for serialization testing
    public static class TestBean {
        public String secret;
        public String value;

        public TestBean(String secret, String value) {
            this.secret = secret;
            this.value = value;
        }
    }

    @Test
    public void testAddPermanentExcludedField() {
        // Arrange: register the field "secret" as permanently excluded for TestBean
        WriteOptionsBuilder.addPermanentExcludedField(TestBean.class, "secret");

        // Act: serialize an instance of TestBean
        TestBean bean = new TestBean("hideMe", "showMe");
        String json = JsonWriter.objectToJson(bean);

        // Assert: the JSON must contain the "value" field but must NOT contain the "secret" field
        assertThat("JSON should contain the included field 'value'",
                json, Matchers.containsString("\"value\""));
        assertThat("JSON should NOT contain the permanently excluded field 'secret'",
                json, Matchers.not(Matchers.containsString("\"secret\"")));
    }
}
