package org.joychou.controller;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;

public class SQLITest {

    private SQLI sqli;

    @Before
    public void setUp() throws Exception {
        sqli = new SQLI();

        Field urlField = SQLI.class.getDeclaredField("url");
        urlField.setAccessible(true);
        urlField.set(sqli, "jdbc:h2:mem:sqli_test;MODE=MySQL;DB_CLOSE_DELAY=-1;INIT=CREATE TABLE IF NOT EXISTS users (id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(255), password VARCHAR(255))\\;MERGE INTO users KEY(id) VALUES (1, 'admin', 'admin123')\\;MERGE INTO users KEY(id) VALUES (2, 'joychou', 'joychou123')");

        Field userField = SQLI.class.getDeclaredField("user");
        userField.setAccessible(true);
        userField.set(sqli, "sa");

        Field passwordField = SQLI.class.getDeclaredField("password");
        passwordField.setAccessible(true);
        passwordField.set(sqli, "");
    }

    @Test
    public void testJdbcSqliVulnLegitimateQuery() {
        String result = sqli.jdbc_sqli_vul("joychou");
        Assert.assertTrue(result.contains("joychou: joychou123"));
        Assert.assertFalse(result.contains("admin: admin123"));
    }

    @Test
    public void testJdbcSqliVulnNonexistentQuery() {
        String result = sqli.jdbc_sqli_vul("nonexistent");
        Assert.assertTrue(result.isEmpty());
    }

    @Test
    public void testJdbcSqliVulnInjectionBlocked() {
        String result = sqli.jdbc_sqli_vul("nonexistent' OR '1'='1");
        Assert.assertFalse(result.contains("admin: admin123"));
        Assert.assertFalse(result.contains("joychou: joychou123"));
        Assert.assertTrue(result.isEmpty());
    }
}
