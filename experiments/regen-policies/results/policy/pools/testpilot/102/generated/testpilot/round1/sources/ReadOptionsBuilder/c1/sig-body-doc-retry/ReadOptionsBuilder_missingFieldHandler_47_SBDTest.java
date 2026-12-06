package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_missingFieldHandler_47_SBDTest {

    /** Simple POJO used for deserialization */
    public static class TestBean {
        public int a;
        public String b;
    }

    @Test
    public void testMissingFieldHandler() {
        // JSON contains a field ("extra") that does not exist on TestBean
        String json = "{\"a\":42,\"b\":\"hello\",\"extra\":\"surprise\"}";

        // Capture information from the MissingFieldHandler
        final boolean[] handlerInvoked = {false};
        final String[] missingFieldName = {null};
        final Object[] missingFieldValue = {null};

        JsonReader.MissingFieldHandler handler = (target, fieldName, value) -> {
            handlerInvoked[0] = true;
            missingFieldName[0] = fieldName;
            missingFieldValue[0] = value;
        };

        // Build the ReadOptions with the custom handler
        ReadOptions options = new ReadOptionsBuilder()
                .missingFieldHandler(handler)
                .build();

        // Perform the read using a JsonReader instance constructed with the options
        JsonReader reader = new JsonReader(options);
        TestBean bean = (TestBean) reader.read(json);

        // Verify that the bean was populated correctly for known fields
        assertEquals(42, bean.a);
        assertEquals("hello", bean.b);

        // Verify that the MissingFieldHandler was called exactly once with the expected data
        assertTrue("MissingFieldHandler should have been invoked", handlerInvoked[0]);
        assertEquals("extra", missingFieldName[0]);
        assertEquals("surprise", missingFieldValue[0]);
    }
}
