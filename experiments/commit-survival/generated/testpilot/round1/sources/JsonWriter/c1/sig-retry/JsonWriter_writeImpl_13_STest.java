package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonWriter#writeImpl(Object, boolean)}.
 */
public class JsonWriter_writeImpl_13_STest {

    // Simple POJO used for testing
    public static class TestBean {
        public int x = 5;
    }

    @Test
    public void testWriteImpl() throws Exception {
        // -----------------------------------------------------------------
        // 1. writeImpl with showType = false  (no type hint should be present)
        // -----------------------------------------------------------------
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        JsonWriter writer1 = new JsonWriter(baos1);
        TestBean bean = new TestBean();

        // invoke the package‑private method via reflection (it is not public)
        java.lang.reflect.Method m = JsonWriter.class.getDeclaredMethod("writeImpl", Object.class, boolean.class);
        m.setAccessible(true);
        m.invoke(writer1, bean, false);

        String jsonNoType = baos1.toString(StandardCharsets.UTF_8.name());
        // The JSON must contain the field and value, but not the @type hint
        assertThat(jsonNoType, Matchers.containsString("\"x\":5"));
        assertThat(jsonNoType, Matchers.not(Matchers.containsString("@type")));

        // -----------------------------------------------------------------
        // 2. writeImpl with showType = true (type hint should be present)
        // -----------------------------------------------------------------
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter writer2 = new JsonWriter(baos2);

        m.invoke(writer2, bean, true);

        String jsonWithType = baos2.toString(StandardCharsets.UTF_8.name());
        // The JSON must contain the field/value and the @type hint with the fully‑qualified class name
        assertThat(jsonWithType, Matchers.containsString("\"x\":5"));
        String expectedTypeHint = "\"@type\":\"" + TestBean.class.getName() + "\"";
        assertThat(jsonWithType, Matchers.containsString(expectedTypeHint));
    }
}
