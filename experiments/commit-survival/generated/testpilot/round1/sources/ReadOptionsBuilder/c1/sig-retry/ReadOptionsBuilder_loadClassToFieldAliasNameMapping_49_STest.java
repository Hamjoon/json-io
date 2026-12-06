package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToFieldAliasNameMapping_49_STest {

    @Test
    public void testLoadClassToFieldAliasNameMapping_FileDoesNotExist_ThrowsException() {
        // Provide a file name that does not exist. The method is expected to throw a
        // JsonIoException indicating that the file could not be read.
        String nonExistentFile = "this_file_does_not_exist_12345.txt";

        try {
            Map<Class<?>, Map<String, String>> result = ReadOptionsBuilder.loadClassToFieldAliasNameMapping(nonExistentFile);
            // If we reach this line, the method did not behave as expected.
            fail("Expected JsonIoException to be thrown for a non‑existent file, but got result: " + result);
        } catch (JsonIoException e) {
            // Verify that the exception message mentions the missing file name.
            assertTrue("Exception message should contain the missing file name",
                    e.getMessage().contains(nonExistentFile));
        }
    }
}
