package org.joychou.controller;

import org.joychou.security.SecurityUtil;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.mock.web.MockHttpServletRequest;

public class CommandInjectTest {

    @Test
    public void testHostFilterLegitimate() {
        Assert.assertEquals("localhost", SecurityUtil.hostFilter("localhost"));
        Assert.assertEquals("localhost:8080", SecurityUtil.hostFilter("localhost:8080"));
        Assert.assertEquals("127.0.0.1:8080", SecurityUtil.hostFilter("127.0.0.1:8080"));
        Assert.assertEquals("example.com", SecurityUtil.hostFilter("example.com"));
        Assert.assertEquals("sub-domain.example.com:443", SecurityUtil.hostFilter("sub-domain.example.com:443"));
    }

    @Test
    public void testHostFilterMalicious() {
        Assert.assertNull(SecurityUtil.hostFilter("localhost; cat /etc/passwd"));
        Assert.assertNull(SecurityUtil.hostFilter("localhost && id"));
        Assert.assertNull(SecurityUtil.hostFilter("localhost | whoami"));
        Assert.assertNull(SecurityUtil.hostFilter("`id`"));
        Assert.assertNull(SecurityUtil.hostFilter("$(id)"));
        Assert.assertNull(SecurityUtil.hostFilter("-v"));
        Assert.assertNull(SecurityUtil.hostFilter(""));
        Assert.assertNull(SecurityUtil.hostFilter(null));
    }

    @Test
    public void testCodeInjectHostBlocked() throws Exception {
        CommandInject controller = new CommandInject();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("host", "localhost; cat /etc/passwd");
        String result = controller.codeInjectHost(request);
        Assert.assertEquals("Bad boy. I got u.", result);
    }
}
