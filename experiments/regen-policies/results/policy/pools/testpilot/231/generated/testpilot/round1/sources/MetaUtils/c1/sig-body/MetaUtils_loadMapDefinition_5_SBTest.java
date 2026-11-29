package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Map;

public class MetaUtils_loadMapDefinition_5_SBTest {

    @Test
    public void testLoadMapDefinition() {
        // ---------- Successful parsing ----------
        final String goodRes = "good.properties";
        final String goodContents = "# this is a comment\n" +
                                    "\n" +
                                    "key1 = value1\n" +
                                    "key2=value2\n";

        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            mocked.when(() -> ClassUtilities.loadResourceAsString(goodRes)).thenReturn(goodContents);

            Map<String, String> result = MetaUtils.loadMapDefinition(goodRes);

            assertEquals("Map should contain exactly two entries", 2, result.size());
            assertThat("Keys should be in insertion order", result.keySet(),
                    Matchers.contains("key1", "key2"));
            assertEquals("value1", result.get("key1"));
            assertEquals("value2", result.get("key2"));
        }

        // ---------- Exception handling ----------
        final String badRes = "bad.properties";

        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            mocked.when(() -> ClassUtilities.loadResourceAsString(badRes))
                  .thenThrow(new RuntimeException("simulated I/O failure"));

            try {
                MetaUtils.loadMapDefinition(badRes);
                fail("Expected IllegalArgumentException to be thrown");
            } catch (IllegalArgumentException e) {
                assertThat(e.getMessage(),
                        Matchers.containsString("Error reading in " + badRes));
            }
        }
    }
}
