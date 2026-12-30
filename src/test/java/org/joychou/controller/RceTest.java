package org.joychou.controller;

import org.junit.Before;
import org.junit.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.File;

import static org.junit.Assert.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class RceTest {

    private Rce rce;
    private MockMvc mockMvc;

    @Before
    public void setUp() {
        rce = new Rce();
        mockMvc = MockMvcBuilders.standaloneSetup(rce).build();
    }

    @Test
    public void testGroovyshellNullOrEmpty() throws Exception {
        mockMvc.perform(get("/rce/groovy"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/rce/groovy").param("content", ""))
                .andExpect(status().isOk());
    }

    @Test
    public void testGroovyshellLegitimateArithmetic() throws Exception {
        mockMvc.perform(get("/rce/groovy").param("content", "10 * 5 + 2"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/rce/groovy").param("content", "'hello ' + 'world'"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/rce/groovy").param("content", "a = 10; b = 20; a + b"))
                .andExpect(status().isOk());
    }

    @Test
    public void testGroovyshellBlockOsCommandExecution() throws Exception {
        File canary = new File("/tmp/canary_unit_test.txt");
        if (canary.exists()) {
            canary.delete();
        }

        mockMvc.perform(get("/rce/groovy").param("content", "['sh', '-c', 'touch /tmp/canary_unit_test.txt'].execute().waitFor()"))
                .andExpect(status().isOk());
        assertFalse("Canary file should not be created", canary.exists());

        mockMvc.perform(get("/rce/groovy").param("content", "\"touch /tmp/canary_unit_test.txt\".execute()"))
                .andExpect(status().isOk());
        assertFalse("Canary file should not be created", canary.exists());
    }

    @Test
    public void testGroovyshellBlockRuntimeExec() throws Exception {
        File canary = new File("/tmp/canary_runtime_test.txt");
        if (canary.exists()) {
            canary.delete();
        }

        mockMvc.perform(get("/rce/groovy").param("content", "Runtime.getRuntime().exec('touch /tmp/canary_runtime_test.txt')"))
                .andExpect(status().isOk());
        assertFalse("Canary file should not be created", canary.exists());
    }

    @Test
    public void testGroovyshellBlockProcessBuilder() throws Exception {
        File canary = new File("/tmp/canary_pb_test.txt");
        if (canary.exists()) {
            canary.delete();
        }

        mockMvc.perform(get("/rce/groovy").param("content", "new ProcessBuilder('touch', '/tmp/canary_pb_test.txt').start()"))
                .andExpect(status().isOk());
        assertFalse("Canary file should not be created", canary.exists());
    }

    @Test
    public void testGroovyshellBlockSystemExit() throws Exception {
        mockMvc.perform(get("/rce/groovy").param("content", "System.exit(0)"))
                .andExpect(status().isOk());
    }
}
