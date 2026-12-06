package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IsMethodAccessorFactory_createIsName_2_STest {

    @Test
    public void testCreateIsName() {
        // Standard field name – should be prefixed with "is" and capitalised.
        String result1 = IsMethodAccessorFactory.createIsName("active");
        assertThat(result1, is("isActive"));

        // Field name already starts with "is" and the third character is uppercase –
        // the method should recognise this as a proper boolean accessor and return it unchanged.
        String result2 = IsMethodAccessorFactory.createIsName("isReady");
        assertThat(result2, is("isReady"));

        // Field name starts with "is" but the third character is lower‑case – it should still be
        // treated as a normal field name and receive the "is" prefix again.
        String result3 = IsMethodAccessorFactory.createIsName("isready");
        assertThat(result3, is("isIsready"));
    }
}
