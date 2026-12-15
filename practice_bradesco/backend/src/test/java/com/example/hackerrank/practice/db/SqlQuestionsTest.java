package com.example.hackerrank.practice.db;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

/**
 * D01–D04 — Executa cada {@code db/questions/D0X.sql} com {@link JdbcTemplate} sobre o schema
 * de apoio ({@code db/schema.sql} + {@code db/data.sql}) e compara com o esperado,
 * <strong>incluindo a ordem</strong>. As colunas são comparadas por posição (os aliases são livres).
 *
 * <p>Banco: H2 em memória com {@code MODE=Oracle}.
 *
 * <h2>Alternativa: dialeto real com Testcontainers</h2>
 * Descomente as dependências no {@code pom.xml} e troque {@link #dataSource()} por:
 * <pre>{@code
 * // Oracle Free
 * static final org.testcontainers.oracle.OracleContainer DB =
 *         new org.testcontainers.oracle.OracleContainer("gvenzl/oracle-free:23-slim-faststart");
 * // ou PostgreSQL
 * static final org.testcontainers.postgresql.PostgreSQLContainer DB =
 *         new org.testcontainers.postgresql.PostgreSQLContainer("postgres:17-alpine");
 *
 * static DataSource dataSource() {
 *     DB.start();
 *     return new DriverManagerDataSource(DB.getJdbcUrl(), DB.getUsername(), DB.getPassword());
 * }
 * }</pre>
 * (No PostgreSQL, troque NUMBER/VARCHAR2 do schema.sql por NUMERIC/VARCHAR.)
 */
class SqlQuestionsTest {

    static JdbcTemplate jdbc;

    static DataSource dataSource() {
        return new DriverManagerDataSource("jdbc:h2:mem:practice_sql;MODE=Oracle;DB_CLOSE_DELAY=-1", "sa", "");
    }

    @BeforeAll
    static void setUp() {
        DataSource ds = dataSource();
        jdbc = new JdbcTemplate(ds);
        jdbc.execute("DROP ALL OBJECTS");
        new ResourceDatabasePopulator(new ClassPathResource("db/schema.sql"), new ClassPathResource("db/data.sql"))
                .execute(ds);
    }

    /** Lê a questão, remove comentários e o ';' final. */
    static String question(String id) {
        try {
            String raw = new ClassPathResource("db/questions/" + id + ".sql").getContentAsString(StandardCharsets.UTF_8);
            String sql = Arrays.stream(raw.split("\n"))
                    .map(line -> line.replaceFirst("--.*$", ""))
                    .collect(Collectors.joining("\n"))
                    .strip();
            while (sql.endsWith(";")) {
                sql = sql.substring(0, sql.length() - 1).strip();
            }
            assertThat(sql).as("%s.sql ainda está vazio: escreva a consulta", id).isNotBlank();
            return sql;
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Executa e normaliza cada célula para String (números sem zeros à direita). */
    static List<List<String>> run(String id) {
        List<Map<String, Object>> rows = jdbc.queryForList(question(id));
        return rows.stream()
                .map(row -> row.values().stream().map(SqlQuestionsTest::normalize).toList())
                .toList();
    }

    static String normalize(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal bd) {
            return bd.stripTrailingZeros().toPlainString();
        }
        if (value instanceof Number n) {
            return new BigDecimal(n.toString()).stripTrailingZeros().toPlainString();
        }
        return value.toString().strip();
    }

    static List<String> row(Object... cells) {
        return Arrays.stream(cells).map(SqlQuestionsTest::normalize).toList();
    }

    // ------------------------------------------------------------------ D01
    static final List<List<String>> D01_EXPECTED = List.of(
            row(1, "Bob", 7000), row(1, "Carol", 7000), row(2, "Grace", 4000), row(6, "Peggy", 3500), row(6, "Trent", 3500));

    // ------------------------------------------------------------------ D02
    static final List<List<String>> D02_EXPECTED = List.of(
            row(4, "Diego", 4, 5000), row(1, "Ana", 4, 1000), row(3, "Carla", 5, 1000));

    // ------------------------------------------------------------------ D03
    static final List<List<String>> D03_EXPECTED = List.of(row(8, "Abel"), row(5, "Elisa"), row(6, "Fabio"));

    // ------------------------------------------------------------------ D04
    static final List<List<String>> D04_EXPECTED = List.of(row("LOW", 4), row("MEDIUM", 10), row("HIGH", 5));

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void D01_shouldReturnSecondHighestDistinctSalaryPerDepartment() {
            assertThat(run("D01")).containsExactlyElementsOf(D01_EXPECTED);
        }

        @Test
        void D02_shouldListCustomersWithMoreThanThreeOrdersIn2025() {
            assertThat(run("D02")).containsExactlyElementsOf(D02_EXPECTED);
        }

        @Test
        void D03_shouldListCustomersWithoutOrdersByName() {
            assertThat(run("D03")).containsExactlyElementsOf(D03_EXPECTED);
        }

        @Test
        void D04_shouldCountOrdersPerClassInOrderLowMediumHigh() {
            assertThat(run("D04")).containsExactlyElementsOf(D04_EXPECTED);
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void D01_shouldIncludeAllTiedEmployees() {
            List<List<String>> result = run("D01");
            assertThat(result).contains(row(1, "Bob", 7000), row(1, "Carol", 7000), row(6, "Peggy", 3500), row(6, "Trent", 3500));
            assertThat(result).as("2º salário DISTINTO, não 2ª linha").doesNotContain(row(1, "Eve", 9000), row(6, "Niaj", 4500));
        }

        @Test
        void D01_shouldSkipDepartmentsWithSingleDistinctSalary() {
            assertThat(run("D01")).extracting(r -> r.get(0)).doesNotContain("3", "4", "5");
        }

        @Test
        void D02_shouldRespect2025BoundariesIncludingTime() {
            List<List<String>> result = run("D02");
            assertThat(result).extracting(r -> r.get(0)).as("Bruno tem só 3 pedidos em 2025").doesNotContain("2");
            assertThat(result).as("Carla: 5 pedidos, inclusive 2025-12-31 23:30").contains(row(3, "Carla", 5, 1000));
        }

        @Test
        void D02_shouldBreakTotalTiesById() {
            List<List<String>> result = run("D02");
            assertThat(result).extracting(r -> r.get(1)).containsSubsequence("Ana", "Carla");
        }

        @Test
        void D03_shouldNotListCustomersWithOrders() {
            assertThat(run("D03")).extracting(r -> r.get(1)).doesNotContain("Ana", "Bruno", "Carla", "Diego", "Gabi");
        }

        @Test
        void D04_shouldClassifyBoundaryValuesCorrectly() {
            // 99.99 → LOW; 100.00 e 999.99 → MEDIUM; 1000.00 → HIGH
            List<List<String>> result = run("D04");
            assertThat(result).hasSize(3);
            assertThat(result.get(0)).containsExactly("LOW", "4");
            assertThat(result.get(1)).containsExactly("MEDIUM", "10");
            assertThat(result.get(2)).containsExactly("HIGH", "5");
        }
    }
}
