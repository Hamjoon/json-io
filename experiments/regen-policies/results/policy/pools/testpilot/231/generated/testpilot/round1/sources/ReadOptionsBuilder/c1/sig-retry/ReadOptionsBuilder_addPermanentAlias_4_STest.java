package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_STest {

    // Simple class used for aliasing
    public static class SampleClass {
        // no content needed
    }

    @Test
    public void testAddPermanentAlias() {
        // Arrange: create a builder and define an alias
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String alias = "sampleAlias";

        // Act: add the permanent alias and build the options
        builder.addPermanentAlias(SampleClass.class, alias);
        ReadOptions options = builder.build();

        // Assert: the alias map inside the built ReadOptions contains the expected entry
        assertNotNull("ReadOptions should not be null", options);
        // In the current API the permanent aliases are exposed via getAliases()
        assertNotNull("Alias map should be initialized", options.getAliases());
        assertTrue("Alias map should contain the added alias",
                options.getAliases().containsKey(alias));
        assertEquals("Alias should map to the correct class",
                SampleClass.class,
                options.getAliases().get(alias));
    }
}
