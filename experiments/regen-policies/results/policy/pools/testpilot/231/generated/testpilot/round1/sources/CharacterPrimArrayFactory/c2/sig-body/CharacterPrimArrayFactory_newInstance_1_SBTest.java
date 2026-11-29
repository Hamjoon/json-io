package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CharacterPrimArrayFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        Resolver resolver = Mockito.mock(Resolver.class); // not used by the method

        // 1) items == null  -> returns null
        JsonObject jObjNull = Mockito.mock(JsonObject.class);
        Mockito.when(jObjNull.getItems()).thenReturn(null);
        Mockito.when(jObjNull.setTarget(null)).thenReturn(null);
        assertNull(factory.newInstance(char[].class, jObjNull, resolver));
        Mockito.verify(jObjNull).setTarget(null);

        // 2) empty array -> returns empty char[]
        JsonObject jObjEmpty = Mockito.mock(JsonObject.class);
        Object[] empty = new Object[0];
        Mockito.when(jObjEmpty.getItems()).thenReturn(empty);
        char[] emptyResult = new char[0];
        Mockito.when(jObjEmpty.setTarget(emptyResult)).thenReturn(emptyResult);
        assertArrayEquals(emptyResult, factory.newInstance(char[].class, jObjEmpty, resolver));
        Mockito.verify(jObjEmpty).setTarget(emptyResult);

        // 3) single String -> returns its char[]
        JsonObject jObjSingle = Mockito.mock(JsonObject.class);
        Object[] single = new Object[]{"abc"};
        Mockito.when(jObjSingle.getItems()).thenReturn(single);
        char[] expected = "abc".toCharArray();
        Mockito.when(jObjSingle.setTarget(expected)).thenReturn(expected);
        assertArrayEquals(expected, factory.newInstance(char[].class, jObjSingle, resolver));
        Mockito.verify(jObjSingle).setTarget(expected);

        // 4) more than one element -> throws JsonIoException with proper message
        JsonObject jObjMulti = Mockito.mock(JsonObject.class);
        Object[] multi = new Object[]{"a", "b"};
        Mockito.when(jObjMulti.getItems()).thenReturn(multi);
        Mockito.when(jObjMulti.getLine()).thenReturn(10);
        Mockito.when(jObjMulti.getCol()).thenReturn(20);
        try {
            factory.newInstance(char[].class, jObjMulti, resolver);
            fail("Expected JsonIoException");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), Matchers.containsString("char[] should only have one String"));
            assertThat(e.getMessage(), Matchers.containsString("found 2"));
            assertThat(e.getMessage(), Matchers.containsString("line 10"));
            assertThat(e.getMessage(), Matchers.containsString("col 20"));
        }
    }
}
