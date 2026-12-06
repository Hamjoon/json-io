package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonValue;               // the annotation
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonWriter#writeUsingCustomWriter(Object, boolean, java.io.Writer)}.
 */
public class JsonWriter_writeUsingCustomWriter_7_SBTest {

    /** Simple bean that supplies a custom JSON representation via @JsonValue. */
    public static class TestBean {
        @JsonValue
        public Map<String, String> toJson() {
            Map<String, String> map = new HashMap<>();
            map.put("custom", "value");
            return map;
        }
    }

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // JsonWriter requires an OutputStream; the stream is not used for the
        // writeUsingCustomWriter method, so a dummy ByteArrayOutputStream is fine.
        JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());

        TestBean bean = new TestBean();

        // ---- with type information ----
        StringWriter withType = new StringWriter();
        boolean usedCustomWithType = jsonWriter.writeUsingCustomWriter(bean, true, withType);
        assertTrue("Custom writer should be used", usedCustomWithType);

        String jsonWithType = withType.toString();
        // custom content must be present
        assertThat(jsonWithType, Matchers.containsString("custom"));
        assertThat(jsonWithType, Matchers.containsString("value"));
        // type information must be present when showType == true
        assertThat(jsonWithType, Matchers.containsString(TestBean.class.getName()));

        // ---- without type information ----
        StringWriter withoutType = new StringWriter();
        boolean usedCustomWithoutType = jsonWriter.writeUsingCustomWriter(bean, false, withoutType);
        assertTrue("Custom writer should be used", usedCustomWithoutType);

        String jsonWithoutType = withoutType.toString();
        // custom content must still be present
        assertThat(jsonWithoutType, Matchers.containsString("custom"));
        assertThat(jsonWithoutType, Matchers.containsString("value"));
        // type information must NOT be present when showType == false
        assertThat(jsonWithoutType, Matchers.not(Matchers.containsString(TestBean.class.getName())));
    }
}
