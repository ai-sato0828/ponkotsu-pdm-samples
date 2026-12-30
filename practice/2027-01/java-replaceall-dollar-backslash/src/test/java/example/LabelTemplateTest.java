package example;

import org.junit.jupiter.api.Test;

import static example.LabelTemplate.*;
import static org.junit.jupiter.api.Assertions.*;

class LabelTemplateTest {
    @Test
    void ordinaryTextCanHideTheProblem() {
        assertEquals("価格 500円", raw("価格 @LABEL@", "500円"));
        assertEquals("価格 500円", flexibleToken("価格 @LABEL@", "500円"));
    }

    @Test
    void dollarAndNumberReferToAMissingGroup() {
        IndexOutOfBoundsException error = assertThrows(IndexOutOfBoundsException.class,
                () -> raw("価格 @LABEL@", "$5"));
        assertEquals("No group 5", error.getMessage());
        assertEquals("価格 $5", fixedToken("価格 @LABEL@", "$5"));
    }

    @Test
    void dollarAloneIsNotAGroupReference() {
        assertThrows(IllegalArgumentException.class, () -> raw("@LABEL@", "$"));
        assertEquals("$", flexibleToken("@LABEL@", "$"));
    }

    @Test
    void aPathCanLoseSeparatorsWithoutAnException() {
        String path = "C:\\work\\out";
        assertEquals("C:workout", raw("@LABEL@", path));
        assertEquals(path, flexibleToken("@LABEL@", path));
        assertEquals(path, fixedToken("@LABEL@", path));
    }

    @Test
    void fixedAndFlexibleTokensDoNotMatchTheSameText() {
        String template = "@LABEL@ / @ LABEL @ / @LABEL@";
        String value = "$5\\box";
        assertEquals("$5\\box / @ LABEL @ / $5\\box", fixedToken(template, value));
        assertEquals("$5\\box / $5\\box / $5\\box", flexibleToken(template, value));
    }

    @Test
    void quoteOnlyTheDataWhenGroupOneIsIntentional() {
        assertEquals("LABEL", "@LABEL@".replaceAll("@(LABEL)@", "$1"));
        assertEquals("LABEL=$1", withName("@LABEL@", "$1"));
    }

    @Test
    void noMatchDoesNotProveThatTheReplacementIsValid() {
        assertEquals("価格未定", raw("価格未定", "$5"));
        assertEquals("価格未定", flexibleToken("価格未定", "$5"));
    }
}
