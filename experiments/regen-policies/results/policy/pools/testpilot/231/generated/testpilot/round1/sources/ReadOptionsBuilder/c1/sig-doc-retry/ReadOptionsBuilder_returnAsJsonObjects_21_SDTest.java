package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SDTest {

    @Test
    public void testReturnAsJsonObjects() throws Exception {
        // Arrange: create a fresh builder with default settings
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable the returnAsJsonObjects option
        builder.returnAsJsonObjects();
        ReadOptions options = builder.build();

        // Assert: the built ReadOptions reports the flag as true
        Field jsonFlag = options.getClass().getDeclaredField("returnAsJsonObjects");
        jsonFlag.setAccessible(true);
        assertTrue("returnAsJsonObjects should be enabled", (Boolean) jsonFlag.get(options));

        // Additionally verify that other related flags remain at their defaults (false)
        Field nativeFlag = options.getClass().getDeclaredField("returnAsNativeObjects");
        nativeFlag.setAccessible(true);
        assertFalse("returnAsNativeObjects should remain disabled", (Boolean) nativeFlag.get(options));
    }
}
