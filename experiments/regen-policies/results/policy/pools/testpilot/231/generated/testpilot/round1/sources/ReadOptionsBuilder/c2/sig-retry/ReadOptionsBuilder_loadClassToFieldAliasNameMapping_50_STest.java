package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.assertThrows;

/**
 * Tests for {@link ReadOptionsBuilder#loadClassToFieldAliasNameMapping(String)}.
 *
 * The original test expected the method to return an empty map when the file could not be found.
 * In reality the method throws an {@link IllegalArgumentException} when the supplied resource
 * cannot be located. This test now verifies that the correct exception is thrown.
 */
public class ReadOptionsBuilder_loadClassToFieldAliasNameMapping_50_STest {

    @Test
    public void testLoadClassToFieldAliasNameMapping_throwsWhenFileMissing() {
        // Use a filename that is guaranteed not to exist on the classpath or filesystem.
        String bogusFileName = "this_file_does_not_exist_1234567890.txt";

        // The method should throw IllegalArgumentException for a missing resource.
        assertThrows(
                IllegalArgumentException.class,
                () -> ReadOptionsBuilder.loadClassToFieldAliasNameMapping(bogusFileName)
        );
    }
}
