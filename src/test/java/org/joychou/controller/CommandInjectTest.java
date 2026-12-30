package org.joychou.controller;

import org.joychou.security.SecurityUtil;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.*;

public class CommandInjectTest {

    private final CommandInject controller = new CommandInject();

    @Test
    public void testCodeInjectLegitimateInput() throws IOException {
        String result = controller.codeInject("/tmp");
        assertNotNull(result);
        assertFalse(result.equals("Bad boy. I got u."));
    }

    @Test
    public void testCodeInjectMaliciousPayloadSemicolon() throws IOException {
        String result = controller.codeInject("/tmp;cat /etc/passwd");
        assertEquals("Bad boy. I got u.", result);
    }

    @Test
    public void testCodeInjectMaliciousPayloadCommandSeparator() throws IOException {
        String result = controller.codeInject(";echo CANARY;touch /tmp/pwned.txt");
        assertEquals("Bad boy. I got u.", result);
    }

    @Test
    public void testCodeInjectNullInput() throws IOException {
        String result = controller.codeInject(null);
        assertEquals("Bad boy. I got u.", result);
    }

    @Test
    public void testCmdFilter() {
        assertEquals("/tmp", SecurityUtil.cmdFilter("/tmp"));
        assertEquals("dir/file.txt", SecurityUtil.cmdFilter("dir/file.txt"));
        assertNull(SecurityUtil.cmdFilter("; whoami"));
        assertNull(SecurityUtil.cmdFilter("/tmp | id"));
        assertNull(SecurityUtil.cmdFilter("/tmp & id"));
        assertNull(SecurityUtil.cmdFilter("`whoami`"));
        assertNull(SecurityUtil.cmdFilter("$(whoami)"));
        assertNull(SecurityUtil.cmdFilter(null));
    }
}
