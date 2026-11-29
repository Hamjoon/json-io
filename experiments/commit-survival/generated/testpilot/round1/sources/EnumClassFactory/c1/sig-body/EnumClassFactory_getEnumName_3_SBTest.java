package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EnumClassFactory_getEnumName_3_SBTest {

    @Test
    public void testGetEnumName() throws Exception {
        // Create a mock that calls real methods (so the protected method is usable)
        EnumClassFactory factory = Mockito.mock(EnumClassFactory.class, Mockito.CALLS_REAL_METHODS);

        // Obtain the protected method via reflection
        Method getEnumName = EnumClassFactory.class.getDeclaredMethod("getEnumName", JsonObject.class);
        getEnumName.setAccessible(true);

        // 1. JsonObject contains only "Enum.name"
        JsonObject onlyEnumName = new JsonObject();
        onlyEnumName.put("Enum.name", "FIRST_VALUE");
        String result1 = (String) getEnumName.invoke(factory, onlyEnumName);
        assertThat(result1, is("FIRST_VALUE"));

        // 2. JsonObject contains only "name"
        JsonObject onlyName = new JsonObject();
        onlyName.put("name", "SECOND_VALUE");
        String result2 = (String) getEnumName.invoke(factory, onlyName);
        assertThat(result2, is("SECOND_VALUE"));

        // 3. JsonObject contains both keys – "Enum.name" should win
        JsonObject both = new JsonObject();
        both.put("Enum.name", "PRIORITY_VALUE");
        both.put("name", "IGNORED_VALUE");
        String result3 = (String) getEnumName.invoke(factory, both);
        assertThat(result3, is("PRIORITY_VALUE"));

        // 4. JsonObject contains neither key – should return null
        JsonObject none = new JsonObject();
        String result4 = (String) getEnumName.invoke(factory, none);
        assertThat(result4, nullValue());
    }
}
