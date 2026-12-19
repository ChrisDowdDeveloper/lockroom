package com.lockroom.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Testcontainers
class ApiApplicationTests {

	@Container
	@ServiceConnection
	static final PostgreSQLContainer POSTGRES =
			 new PostgreSQLContainer("postgres:17-alpine")
					 .withDatabaseName("lockeroom_test");

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void contextLoads() {}

	@Test
	void databaseConnectionIsSuccessful() {
		Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);

		assertEquals(1, result);
	}

}
