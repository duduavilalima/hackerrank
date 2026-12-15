package com.example.hackerrank.practice.db;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

/**
 * D05 — Aplica {@code db/D05_schema.sql} num banco H2 isolado (um por teste) e verifica as
 * restrições: UNIQUE da matrícula, CHECK da nota e FK sem cascade.
 *
 * <p>Contrato de nomes: {@code students(id, name)}, {@code courses(id, name)},
 * {@code enrollments(student_id, course_id, grade, enrolled_at)}.
 */
class D05SchemaTest {

    JdbcTemplate jdbc;

    @BeforeEach
    void applySchema() throws java.io.IOException {
        String ddl = new ClassPathResource("db/D05_schema.sql").getContentAsString(java.nio.charset.StandardCharsets.UTF_8)
                .replaceAll("(?m)--.*$", "").strip();
        assertThat(ddl).as("db/D05_schema.sql ainda está vazio: escreva o DDL").isNotBlank();
        DataSource ds = new DriverManagerDataSource(
                "jdbc:h2:mem:d05_" + UUID.randomUUID().toString().replace("-", "") + ";MODE=Oracle;DB_CLOSE_DELAY=-1", "sa", "");
        new ResourceDatabasePopulator(new ClassPathResource("db/D05_schema.sql")).execute(ds);
        jdbc = new JdbcTemplate(ds);
    }

    void seedStudentAndCourse() {
        jdbc.update("INSERT INTO students (id, name) VALUES (1, 'Lia')");
        jdbc.update("INSERT INTO students (id, name) VALUES (2, 'Rui')");
        jdbc.update("INSERT INTO courses (id, name) VALUES (10, 'SQL')");
        jdbc.update("INSERT INTO courses (id, name) VALUES (20, 'Java')");
    }

    int enroll(int student, int course, Object grade) {
        return jdbc.update("INSERT INTO enrollments (student_id, course_id, grade, enrolled_at) VALUES (?, ?, ?, DATE '2025-03-01')",
                student, course, grade);
    }

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void D05_schemaCreatesTheThreeTables() {
            seedStudentAndCourse();
            assertThat(enroll(1, 10, 8.5)).isEqualTo(1);
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM enrollments", Integer.class)).isEqualTo(1);
        }

        @Test
        void D05_gradeMayBeNullWhileCourseInProgress() {
            seedStudentAndCourse();
            assertThatCode(() -> enroll(1, 10, null)).doesNotThrowAnyException();
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void D05_studentCannotEnrollTwiceInSameCourse() {
            seedStudentAndCourse();
            enroll(1, 10, null);
            assertThatThrownBy(() -> enroll(1, 10, 7)).isInstanceOf(DataAccessException.class);
        }

        @Test
        void D05_sameStudentCanEnrollInDifferentCourses() {
            seedStudentAndCourse();
            enroll(1, 10, null);
            assertThatCode(() -> enroll(1, 20, null)).doesNotThrowAnyException();
            assertThatCode(() -> enroll(2, 10, null)).doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(doubles = {0, 10, 5.5})
        void D05_gradeWithinZeroToTenIsAccepted(double grade) {
            seedStudentAndCourse();
            assertThatCode(() -> enroll(1, 10, grade)).doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(doubles = {-0.5, 10.5, 11, -1})
        void D05_gradeOutsideZeroToTenIsRejected(double grade) {
            seedStudentAndCourse();
            assertThatThrownBy(() -> enroll(1, 10, grade)).isInstanceOf(DataAccessException.class);
        }

        @Test
        void D05_enrollmentRequiresExistingStudentAndCourse() {
            seedStudentAndCourse();
            assertThatThrownBy(() -> enroll(99, 10, null)).isInstanceOf(DataAccessException.class);
            assertThatThrownBy(() -> enroll(1, 99, null)).isInstanceOf(DataAccessException.class);
        }

        @Test
        void D05_deletingCourseWithEnrollmentsFails() {
            seedStudentAndCourse();
            enroll(1, 10, 9);

            assertThatThrownBy(() -> jdbc.update("DELETE FROM courses WHERE id = 10")).isInstanceOf(DataAccessException.class);
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM enrollments", Integer.class))
                    .as("sem cascade: a matrícula continua lá").isEqualTo(1);
        }

        @Test
        void D05_deletingCourseWithoutEnrollmentsSucceeds() {
            seedStudentAndCourse();
            assertThat(jdbc.update("DELETE FROM courses WHERE id = 20")).isEqualTo(1);
        }
    }
}
