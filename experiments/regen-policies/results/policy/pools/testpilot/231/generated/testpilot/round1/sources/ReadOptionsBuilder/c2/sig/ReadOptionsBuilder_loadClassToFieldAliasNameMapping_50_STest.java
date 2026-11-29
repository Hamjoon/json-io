package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToFieldAliasNameMapping_50_STest {

    @Test
    public void testLoadClassToFieldAliasNameMapping() {
        // Use a filename that is guaranteed not to exist on the classpath or filesystem.
        String bogusFileName = "this_file_does_not_exist_1234567890.txt";

        // Invoke the static method under test.
        Map<Class<?>, Map<String, String>> mapping = ReadOptionsBuilder.loadClassToFieldAliasNameMapping(bogusFileName);

        // Verify that the method never returns null and returns an empty map for a missing file.
        assertNotNull("The returned mapping should never be null", mapping);
        assertTrue("The mapping should be empty when the file cannot be found", mapping.isEmpty());
    }
}
