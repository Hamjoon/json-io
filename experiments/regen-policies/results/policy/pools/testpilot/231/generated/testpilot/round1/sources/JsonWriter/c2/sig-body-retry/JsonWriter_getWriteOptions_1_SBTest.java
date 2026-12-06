package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;

import static org.junit.Assert.*;

public class JsonWriter_getWriteOptions_1_SBTest {

    @Test
    public void testGetWriteOptions() throws Exception {
        // Arrange – create an Options instance and pass it to the JsonWriter constructor
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter.Options customOptions = new JsonWriter.Options();
        // set a non‑default value to be able to recognise the instance later
        customOptions.showType = true;

        // Act – create a writer with the custom options
        JsonWriter writerWithCustom = new JsonWriter(baos, customOptions);

        // Assert – the writer should return the exact same Options instance
        assertSame(
                "JsonWriter#getWriteOptions should return the instance supplied to the constructor",
                customOptions,
                writerWithCustom.getWriteOptions()
        );

        // Act – create a writer using the default constructor (no explicit options)
        JsonWriter writerDefault = new JsonWriter(baos);

        // Assert – a non‑null Options object must be created by default
        assertNotNull(
                "JsonWriter#getWriteOptions should never return null",
                writerDefault.getWriteOptions()
        );

        // The default options object must be a different instance from the custom one
        assertNotSame(
                "Default Options should be a distinct instance from a custom one",
                customOptions,
                writerDefault.getWriteOptions()
        );
    }
}
