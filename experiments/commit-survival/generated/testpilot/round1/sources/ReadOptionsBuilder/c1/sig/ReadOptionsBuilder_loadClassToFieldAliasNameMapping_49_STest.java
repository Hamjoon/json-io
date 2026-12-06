package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToFieldAliasNameMapping_49_STest {

    @Test
    public void testLoadClassToFieldAliasNameMapping() {
        // Provide a file name that does not exist. The method is expected to handle this
        // situation gracefully and return an empty map rather than throwing an exception.
        String nonExistentFile = "this_file_does_not_exist_12345.txt";

        Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping(nonExistentFile);

        // The result should never be null.
        assertNotNull("The returned map should not be null even when the file does not exist.", result);

        // Since the file does not exist, the map should be empty.
        assertTrue("The returned map should be empty for a non‑existent file.", result.isEmpty());
    }
}
