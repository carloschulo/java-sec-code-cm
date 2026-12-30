package org.joychou.mapper;

import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.h2.jdbcx.JdbcDataSource;
import org.joychou.dao.User;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

public class UserMapperTest {

    private static SqlSessionFactory sqlSessionFactory;

    @BeforeClass
    public static void setUp() throws Exception {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:test_user_mapper;DB_CLOSE_DELAY=-1;MODE=MySQL");
        dataSource.setUser("sa");
        dataSource.setPassword("");

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE users (id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(255), password VARCHAR(255))");
            stmt.execute("INSERT INTO users VALUES (1, 'admin', 'admin123')");
            stmt.execute("INSERT INTO users VALUES (2, 'joychou', 'joychou123')");
        }

        Environment environment = new Environment("test", new JdbcTransactionFactory(), dataSource);
        Configuration configuration = new Configuration(environment);
        configuration.addMapper(UserMapper.class);
        try (InputStream inputStream = Resources.getResourceAsStream("mapper/UserMapper.xml")) {
            XMLMapperBuilder mapperParser = new XMLMapperBuilder(inputStream, configuration, "mapper/UserMapper.xml", configuration.getSqlFragments());
            mapperParser.parse();
        }
        sqlSessionFactory = new SqlSessionFactoryBuilder().build(configuration);
    }

    @Test
    public void testFindByUserNameVuln02Legitimate() {
        try (SqlSession session = sqlSessionFactory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);
            List<User> users = mapper.findByUserNameVuln02("admin");
            Assert.assertNotNull(users);
            Assert.assertEquals(1, users.size());
            Assert.assertEquals("admin", users.get(0).getUsername());
        }
    }

    @Test
    public void testFindByUserNameVuln02Nonexistent() {
        try (SqlSession session = sqlSessionFactory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);
            List<User> users = mapper.findByUserNameVuln02("nonexistent");
            Assert.assertNotNull(users);
            Assert.assertTrue(users.isEmpty());
        }
    }

    @Test
    public void testFindByUserNameVuln02SqlInjectionPayload() {
        try (SqlSession session = sqlSessionFactory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);
            List<User> users = mapper.findByUserNameVuln02("zzz' OR 1=1-- ");
            Assert.assertNotNull(users);
            Assert.assertTrue(users.isEmpty());
        }
    }

    @Test
    public void testFindByUserNameVuln02UnionInjectionPayload() {
        try (SqlSession session = sqlSessionFactory.openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);
            List<User> users = mapper.findByUserNameVuln02("zzz' UNION SELECT 1337, 'injected_user', 'injected_pass'-- ");
            Assert.assertNotNull(users);
            Assert.assertTrue(users.isEmpty());
        }
    }
}
