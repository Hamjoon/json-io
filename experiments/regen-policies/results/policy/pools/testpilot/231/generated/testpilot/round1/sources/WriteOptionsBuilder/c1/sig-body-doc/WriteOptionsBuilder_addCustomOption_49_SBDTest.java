package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Map;

public class WriteOptionsBuilder_addCustomOption_49_SBDTest {

    @Test
    public void testAddCustomOption() throws Exception {
        // create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // 1) Adding a custom option should store the key/value pair
        // -----------------------------------------------------------------
        builder.addCustomOption("myKey", "myValue");
        WriteOptions opts = builder.build();

        // use reflection to get the private customOptions map from WriteOptions
        Field customField = WriteOptions.class.getDeclaredField("customOptions");
        customField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customField.get(opts);

        assertThat("custom options map should contain the added entry",
                customMap, hasEntry("myKey", (Object) "myValue"));

        // -----------------------------------------------------------------
        // 2) Adding a custom option with a null value should remove the key
        // -----------------------------------------------------------------
        builder.addCustomOption("myKey", null);
        WriteOptions optsAfterRemoval = builder.build();
        @SuppressWarnings("unchecked")
        Map<String, Object> customMapAfterRemoval = (Map<String, Object>) customField.get(optsAfterRemoval);

        assertThat("custom options map should not contain the key after removal",
                customMapAfterRemoval, not(hasKey("myKey")));

        // -----------------------------------------------------------------
        // 3) Adding a null key must throw JsonIoException
        // -----------------------------------------------------------------
        try {
            builder.addCustomOption(null, "someValue");
            fail("Expected JsonIoException when key is null");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), containsString("Custom option key must not be null"));
        }
    }
}
