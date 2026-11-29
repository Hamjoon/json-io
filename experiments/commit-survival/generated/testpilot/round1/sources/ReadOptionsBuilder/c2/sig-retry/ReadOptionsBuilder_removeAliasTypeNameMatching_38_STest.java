package com.cedarsoftware.io;

import com.cedarsoftware.util.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_38_STest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Arrange – create a builder and add a pattern‑based alias
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String pattern = "com.example.*";
        builder.addAliasTypeNameMatching(pattern, String.class);

        // Verify the pattern is present before removal
        Field mapField = builder.getClass().getDeclaredField("aliasTypeNameMatching");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMapBefore = (Map<String, Class<?>>) mapField.get(builder);
        assertTrue("Alias map should contain the pattern before removal", aliasMapBefore.containsKey(pattern));

        // Act – remove the pattern
        builder.removeAliasTypeNameMatching(pattern);

        // Assert – the pattern is no longer present
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMapAfter = (Map<String, Class<?>>) mapField.get(builder);
        assertFalse("Alias map should not contain the pattern after removal", aliasMapAfter.containsKey(pattern));
        assertTrue("Alias map should be empty after removal", aliasMapAfter.isEmpty());
    }
}
