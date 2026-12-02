package com.ua.gamestore;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class LiquibaseMigrationIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void changelogRecordsAllChangeSets() {
        List<String> ids = jdbcTemplate.queryForList(
                "SELECT id FROM databasechangelog ORDER BY orderexecuted",
                String.class
        );

        assertThat(ids).contains(
                "001-create-games",
                "002-seed-games",
                "003-seed-more-games",
                "004-create-discounted-view",
                "004-create-count-function",
                "005-fts-search-vector"
        );
    }

    @Test
    void gamesTableExists() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_name = 'games'",
                Integer.class
        );

        assertThat(count).isEqualTo(1);
    }
}
