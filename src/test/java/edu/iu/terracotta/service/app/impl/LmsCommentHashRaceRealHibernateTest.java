package edu.iu.terracotta.service.app.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Date;
import java.util.UUID;
import java.util.function.Supplier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.jpa.EntityManagerHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import edu.iu.Terracotta;
import edu.iu.terracotta.connectors.generic.dao.entity.lti.LtiContextEntity;
import edu.iu.terracotta.connectors.generic.dao.entity.lti.LtiMembershipEntity;
import edu.iu.terracotta.connectors.generic.dao.entity.lti.LtiUserEntity;
import edu.iu.terracotta.connectors.generic.dao.entity.lti.PlatformDeployment;
import edu.iu.terracotta.connectors.generic.dao.entity.lti.ToolDeployment;
import edu.iu.terracotta.connectors.generic.dao.model.enums.LmsConnector;
import edu.iu.terracotta.connectors.generic.dao.repository.lti.LtiContextRepository;
import edu.iu.terracotta.connectors.generic.dao.repository.lti.LtiMembershipRepository;
import edu.iu.terracotta.connectors.generic.dao.repository.lti.LtiUserRepository;
import edu.iu.terracotta.connectors.generic.dao.repository.lti.PlatformDeploymentRepository;
import edu.iu.terracotta.connectors.generic.dao.repository.lti.ToolDeploymentRepository;
import edu.iu.terracotta.dao.entity.Assessment;
import edu.iu.terracotta.dao.entity.Assignment;
import edu.iu.terracotta.dao.entity.Condition;
import edu.iu.terracotta.dao.entity.Experiment;
import edu.iu.terracotta.dao.entity.Exposure;
import edu.iu.terracotta.dao.entity.Participant;
import edu.iu.terracotta.dao.entity.Submission;
import edu.iu.terracotta.dao.entity.Treatment;
import edu.iu.terracotta.dao.repository.AssessmentRepository;
import edu.iu.terracotta.dao.repository.AssignmentRepository;
import edu.iu.terracotta.dao.repository.ConditionRepository;
import edu.iu.terracotta.dao.repository.ExperimentRepository;
import edu.iu.terracotta.dao.repository.ExposureRepository;
import edu.iu.terracotta.dao.repository.ParticipantRepository;
import edu.iu.terracotta.dao.repository.SubmissionRepository;
import edu.iu.terracotta.dao.repository.TreatmentRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

/**
 * Two sends of the same submission's grade at once, each with its own Hibernate session, while
 * an instructor edits that submission: each loaded it before either send changed the hash of the
 * comment last sent to the LMS.
 */
@SpringBootTest(
    classes = Terracotta.class,
    properties = {
        "aws.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:lms-comment-hash-race-it;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=sa",
        "spring.liquibase.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
    }
)
@ActiveProfiles("test")
class LmsCommentHashRaceRealHibernateTest {

    private static final String SENT_HASH = "hash-of-the-comment-already-sent";
    private static final String NEW_HASH = "hash-of-the-new-comment";

    @Autowired private PlatformDeploymentRepository platformDeploymentRepository;
    @Autowired private ToolDeploymentRepository toolDeploymentRepository;
    @Autowired private LtiContextRepository ltiContextRepository;
    @Autowired private LtiUserRepository ltiUserRepository;
    @Autowired private LtiMembershipRepository ltiMembershipRepository;
    @Autowired private ExperimentRepository experimentRepository;
    @Autowired private ExposureRepository exposureRepository;
    @Autowired private AssignmentRepository assignmentRepository;
    @Autowired private ConditionRepository conditionRepository;
    @Autowired private TreatmentRepository treatmentRepository;
    @Autowired private AssessmentRepository assessmentRepository;
    @Autowired private ParticipantRepository participantRepository;
    @Autowired private SubmissionRepository submissionRepository;
    @Autowired private EntityManagerFactory entityManagerFactory;
    @Autowired private PlatformTransactionManager transactionManager;

    private long submissionId;

    @BeforeEach
    void seed() {
        PlatformDeployment platformDeployment = platformDeploymentRepository.saveAndFlush(
            PlatformDeployment.builder()
                .iss("https://issuer.example.org")
                .clientId(UUID.randomUUID().toString())
                .oidcEndpoint("https://issuer.example.org/oidc")
                .enableAutomaticDeployments(false)
                .lmsConnector(LmsConnector.CANVAS)
                .build()
        );
        ToolDeployment toolDeployment = toolDeploymentRepository.saveAndFlush(
            ToolDeployment.builder().ltiDeploymentId(UUID.randomUUID().toString()).platformDeployment(platformDeployment).build()
        );
        LtiContextEntity ltiContextEntity = ltiContextRepository.saveAndFlush(
            LtiContextEntity.builder().contextKey(UUID.randomUUID().toString()).toolDeployment(toolDeployment).build()
        );
        LtiUserEntity student = ltiUserRepository.saveAndFlush(new LtiUserEntity(UUID.randomUUID().toString(), new Date(), platformDeployment));
        LtiMembershipEntity membership = ltiMembershipRepository.saveAndFlush(
            LtiMembershipEntity.builder().context(ltiContextEntity).user(student).role(0).build()
        );
        Experiment experiment = experimentRepository.saveAndFlush(
            Experiment.builder().platformDeployment(platformDeployment).ltiContextEntity(ltiContextEntity).title("Experiment").build()
        );
        Exposure exposure = exposureRepository.saveAndFlush(Exposure.builder().experiment(experiment).title("Exposure 1").build());
        Assignment assignment = assignmentRepository.saveAndFlush(Assignment.builder().exposure(exposure).title("Assignment 1").build());
        Condition condition = conditionRepository.saveAndFlush(Condition.builder().experiment(experiment).name("Condition A").build());
        Treatment treatment = treatmentRepository.saveAndFlush(Treatment.builder().condition(condition).assignment(assignment).build());
        Assessment assessment = assessmentRepository.saveAndFlush(Assessment.builder().treatment(treatment).title("Assessment").build());
        Participant participant = participantRepository.saveAndFlush(
            Participant.builder().experiment(experiment).ltiUserEntity(student).ltiMembershipEntity(membership).build()
        );
        Submission submission = submissionRepository.saveAndFlush(Submission.builder().participant(participant).assessment(assessment).build());

        submissionId = submission.getSubmissionId();
    }

    @Test
    void onlyOneOfTwoOverlappingSendsClaimsTheCommentAndAnEditIsStillSaved() {
        Session first = new Session();
        Session second = new Session();
        Session edit = new Session();
        first.run(() -> submissionRepository.findById(submissionId).orElseThrow());
        second.run(() -> submissionRepository.findById(submissionId).orElseThrow());
        Submission editedCopy = edit.run(() -> submissionRepository.findById(submissionId).orElseThrow());
        int versionBefore = editedCopy.getVersion();

        // neither had sent a comment yet, so both expect no hash
        assertEquals(1, first.run(() -> submissionRepository.replaceLmsCommentHash(submissionId, null, NEW_HASH)));
        assertEquals(0, second.run(() -> submissionRepository.replaceLmsCommentHash(submissionId, null, NEW_HASH)));

        Submission saved = reload();
        assertEquals(NEW_HASH, saved.getLmsCommentHash());
        assertEquals(versionBefore, saved.getVersion());

        // the version didn't change, so the edit is still saved
        edit.run(() -> {
            editedCopy.setTotalAlteredGrade(5F);
            return submissionRepository.saveAndFlush(editedCopy);
        });

        first.close();
        second.close();
        edit.close();
    }

    @Test
    void replaceLmsCommentHashOnlyChangesTheExpectedHash() {
        assertEquals(1, submissionRepository.replaceLmsCommentHash(submissionId, null, SENT_HASH));
        assertEquals(0, submissionRepository.replaceLmsCommentHash(submissionId, null, NEW_HASH));
        assertEquals(SENT_HASH, reload().getLmsCommentHash());

        assertEquals(1, submissionRepository.replaceLmsCommentHash(submissionId, SENT_HASH, NEW_HASH));
        assertEquals(NEW_HASH, reload().getLmsCommentHash());

        // a post that failed puts back no hash at all
        assertEquals(1, submissionRepository.replaceLmsCommentHash(submissionId, NEW_HASH, null));
        assertNull(reload().getLmsCommentHash());
    }

    private Submission reload() {
        Session session = new Session();

        try {
            return session.run(() -> submissionRepository.findById(submissionId).orElseThrow());
        } finally {
            session.close();
        }
    }

    // one send or edit: its own session, bound to the thread only while it runs
    private class Session {

        private final EntityManager entityManager = entityManagerFactory.createEntityManager();

        <T> T run(Supplier<T> work) {
            TransactionSynchronizationManager.bindResource(entityManagerFactory, new EntityManagerHolder(entityManager));

            try {
                return new TransactionTemplate(transactionManager).execute(status -> work.get());
            } finally {
                TransactionSynchronizationManager.unbindResource(entityManagerFactory);
            }
        }

        void close() {
            entityManager.close();
        }

    }

}
