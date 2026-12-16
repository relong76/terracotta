package edu.iu.terracotta.dao.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import edu.iu.Terracotta;
import edu.iu.terracotta.dao.model.enums.QuestionTypes;

/**
 * Boots the real Spring/Hibernate context to verify that
 * {@link QuestionSubmissionRepository#findSubmissionIdsAwaitingManualGrade} finds, in one query,
 * the same submissions SubmissionService.isManualGradingNeeded does one at a time: an essay or file
 * question worth points without a grade yet.
 */
@SpringBootTest(
    classes = Terracotta.class,
    properties = {
        "aws.enabled=false",
        // isolated in-memory H2 instance, overriding any ambient/profile-based datasource
        "spring.datasource.url=jdbc:h2:mem:question-submission-awaiting-manual-grade-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=sa",
        "spring.liquibase.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
    }
)
@ActiveProfiles("test")
class QuestionSubmissionRepositoryAwaitingManualGradeQueryTest {

    private static final List<QuestionTypes> MANUALLY_GRADED = List.of(QuestionTypes.ESSAY, QuestionTypes.FILE);

    @Autowired private QuestionSubmissionRepository questionSubmissionRepository;
    @Autowired private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void seed() {
        // only the rows on the query's join path matter, so skip the unrelated parents
        jdbcTemplate.execute("SET REFERENTIAL_INTEGRITY FALSE");

        // H2 commits on SET REFERENTIAL_INTEGRITY, so a test transaction can't roll the seed back
        for (String table : new String[] {"terr_question_submission", "terr_submission", "terr_question", "terr_assessment"}) {
            jdbcTemplate.execute("DELETE FROM " + table);
        }

        for (long id = 1; id <= 2; id++) {
            jdbcTemplate.update("""
                INSERT INTO terr_assessment (assessment_id, treatment_treatment_id, allow_student_view_correct_answers,
                    allow_student_view_responses, auto_submit, multiple_submission_scoring_scheme, uuid, entity_version, created_at)
                VALUES (?, ?, false, false, false, 'MOST_RECENT', RANDOM_UUID(), 0, CURRENT_TIMESTAMP)
                """, id, id);
        }

        // question, assessment, type, points
        insertQuestion(1, 1, "ESSAY", 5F);
        insertQuestion(2, 1, "FILE", 5F);
        insertQuestion(3, 1, "MC", 5F);
        insertQuestion(4, 1, "ESSAY", 0F);
        insertQuestion(5, 2, "ESSAY", 5F);

        // submission, assessment
        for (long id = 1; id <= 6; id++) {
            insertSubmission(id, id == 6 ? 2 : 1);
        }

        // question submission, question, submission, altered grade
        // 1: an ungraded essay worth points
        insertQuestionSubmission(1, 1, 1, null);
        // 2: an ungraded file upload worth points, and an ungraded essay worth points beside it
        insertQuestionSubmission(2, 2, 2, null);
        insertQuestionSubmission(3, 1, 2, null);
        // 3: its essay is graded
        insertQuestionSubmission(4, 1, 3, 4F);
        // 4: only multiple choice
        insertQuestionSubmission(5, 3, 4, null);
        // 5: an essay worth no points
        insertQuestionSubmission(6, 4, 5, null);
        // 6: an ungraded essay, but on the other assessment
        insertQuestionSubmission(7, 5, 6, null);

        jdbcTemplate.execute("SET REFERENTIAL_INTEGRITY TRUE");
    }

    @Test
    void findsSubmissionsWithAnUngradedEssayOrFileWorthPoints() {
        List<Long> ids = questionSubmissionRepository.findSubmissionIdsAwaitingManualGrade(1L, MANUALLY_GRADED);

        // once each, though submission 2 has two questions waiting
        assertEquals(2, ids.size());
        assertEquals(Set.of(1L, 2L), new HashSet<>(ids));
    }

    @Test
    void scopesSubmissionsToTheAssessment() {
        assertEquals(List.of(6L), questionSubmissionRepository.findSubmissionIdsAwaitingManualGrade(2L, MANUALLY_GRADED));
        assertTrue(questionSubmissionRepository.findSubmissionIdsAwaitingManualGrade(999L, MANUALLY_GRADED).isEmpty());
    }

    private void insertQuestion(long id, long assessmentId, String type, float points) {
        jdbcTemplate.update("""
            INSERT INTO terr_question (question_id, assessment_assessment_id, question_type, points, uuid, entity_version, created_at)
            VALUES (?, ?, ?, ?, RANDOM_UUID(), 0, CURRENT_TIMESTAMP)
            """, id, assessmentId, type, points);
    }

    private void insertSubmission(long id, long assessmentId) {
        jdbcTemplate.update("""
            INSERT INTO terr_submission (submission_id, assessment_assessment_id, participant_id, grade_overridden, late_submission,
                uuid, entity_version, created_at)
            VALUES (?, ?, 1, false, false, RANDOM_UUID(), 0, CURRENT_TIMESTAMP)
            """, id, assessmentId);
    }

    private void insertQuestionSubmission(long id, long questionId, long submissionId, Float alteredGrade) {
        jdbcTemplate.update("""
            INSERT INTO terr_question_submission (question_submission_id, question_question_id, submission_submission_id, altered_grade,
                uuid, entity_version, created_at)
            VALUES (?, ?, ?, ?, RANDOM_UUID(), 0, CURRENT_TIMESTAMP)
            """, id, questionId, submissionId, alteredGrade);
    }

}
