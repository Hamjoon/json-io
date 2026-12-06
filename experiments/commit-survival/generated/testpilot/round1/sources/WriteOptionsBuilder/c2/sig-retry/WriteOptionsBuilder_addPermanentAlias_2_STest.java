package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentAlias(Class, String)}.
 */
public class WriteOptionsBuilder_addPermanentAlias_2_STest {

    @Test
    public void testAddPermanentAlias() {
        // Simple bean used for serialization
        class SampleBean {
            public int value = 42;
        }

        SampleBean bean = new SampleBean();

        // Serialize before adding the permanent alias – the JSON should contain the fully‑qualified class name,
        // not the alias we are about to register.
        String jsonBefore = JsonWriter.objectToJson(bean, new WriteOptionsBuilder().build());
        assertThat("JSON before alias registration should not contain the alias",
                jsonBefore, Matchers.not(Matchers.containsString("~SampleAlias")));

        // Register a permanent alias for the SampleBean class.
        WriteOptionsBuilder.addPermanentAlias(SampleBean.class, "SampleAlias");

        // Serialize again – the JSON should now contain the alias prefixed with '~'.
        String jsonAfter = JsonWriter.objectToJson(bean, new WriteOptionsBuilder().build());
        assertThat("JSON after alias registration should contain the alias",
                jsonAfter, Matchers.containsString("~SampleAlias"));
    }
}
