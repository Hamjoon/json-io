package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class CharacterPrimArrayFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();

        // ---------- Scenario 1: items == null ----------
        JsonObject jObjNull = mock(JsonObject.class);
        when(jObjNull.getItems()).thenReturn(null);
        when(jObjNull.setTarget(null)).thenReturn(null);

        char[] resultNull = factory.newInstance(char[].class, jObjNull, null);
        assertNull("Result should be null when JsonObject items are null", resultNull);
        verify(jObjNull).setTarget(null);

        // ---------- Scenario 2: empty array ----------
        JsonObject jObjEmpty = mock(JsonObject.class);
        Object[] emptyItems = new Object[0];
        when(jObjEmpty.getItems()).thenReturn(emptyItems);
        when(jObjEmpty.setTarget(new char[0])).thenReturn(new char[0]);

        char[] resultEmpty = factory.newInstance(char[].class, jObjEmpty, null);
        assertArrayEquals("Result should be an empty char array", new char[0], resultEmpty);
        verify(jObjEmpty).setTarget(new char[0]);

        // ---------- Scenario 3: single String ----------
        JsonObject jObjSingle = mock(JsonObject.class);
        String singleString = "abc";
        Object[] singleItem = new Object[]{singleString};
        char[] expectedChars = singleString.toCharArray();
        when(jObjSingle.getItems()).thenReturn(singleItem);
        when(jObjSingle.setTarget(expectedChars)).thenReturn(expectedChars);

        char[] resultSingle = factory.newInstance(char[].class, jObjSingle, null);
        assertArrayEquals("Result should be char array of the single string", expectedChars, resultSingle);
        verify(jObjSingle).setTarget(expectedChars);

        // ---------- Scenario 4: more than one element (exception) ----------
        JsonObject jObjMany = mock(JsonObject.class);
        Object[] manyItems = new Object[]{"a", "b"};
        when(jObjMany.getItems()).thenReturn(manyItems);
        when(jObjMany.getLine()).thenReturn(10);
        when(jObjMany.getCol()).thenReturn(20);

        try {
            factory.newInstance(char[].class, jObjMany, null);
            fail("Expected JsonIoException for multiple items in char[]");
        } catch (JsonIoException ex) {
            String expectedMessage = "char[] should only have one String in the [], found 2, line 10, col 20";
            assertEquals("Exception message should match expected", expectedMessage, ex.getMessage());
        }

        // Verify that setTarget was never called for the exception case
        verify(jObjMany, never()).setTarget(any());
    }
}
