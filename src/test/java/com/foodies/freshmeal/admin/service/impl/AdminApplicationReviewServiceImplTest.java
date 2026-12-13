
package com.foodies.freshmeal.admin.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.query.Query;

import com.foodies.freshmeal.admin.constants.ApplicationReviewActionConstant;
import com.foodies.freshmeal.admin.constants.ApplicationStatusConstant;
import com.foodies.freshmeal.admin.constants.ApplicationType;
import com.foodies.freshmeal.admin.dto.ApplicationApprovalDTO;
import com.foodies.freshmeal.admin.dto.ApplicationStatusTransitionDTO;
import com.foodies.freshmeal.admin.entity.ApplicationReviewEntity;
import com.foodies.freshmeal.admin.repo.IApplicationReviewRepository;
import com.foodies.freshmeal.admin.valueObject.ApplicationReviewHistory;
import com.foodies.freshmeal.common.constants.RoleType;
import com.foodies.freshmeal.common.exception.BusinessException;
import com.foodies.freshmeal.common.io.service.IServiceContext;
import com.foodies.freshmeal.common.io.service.IServiceInput;
import com.foodies.freshmeal.common.io.service.impl.ServiceInput;
import com.foodies.freshmeal.common.sequence.service.IDatabaseSequenceService;
import com.foodies.freshmeal.user.dto.UserRoleAssignmentDTO;
import com.foodies.freshmeal.user.entity.UserProfile;
import com.foodies.freshmeal.user.service.IUserService;

/**
 * Unit tests for {@link AdminApplicationReviewServiceImpl}.
 *
 * <p>
 * Tests application-review business operations independently
 * of the Spring application context and MongoDB infrastructure.
 * </p>
 */
@ExtendWith(MockitoExtension.class)
class AdminApplicationReviewServiceImplTest {

    /**
     * Mock application review repository.
     */
    @Mock
    private IApplicationReviewRepository applicationReviewRepository;

    /**
     * Mock database sequence service.
     */
    @Mock
    private IDatabaseSequenceService databaseSequenceService;

    /**
     * Mock user service.
     */
    @Mock
    private IUserService userService;

    /**
     * Service under test.
     */
    @InjectMocks
    private AdminApplicationReviewServiceImpl adminApplicationReviewService;

    // =========================================================================
    // Application Approval
    // =========================================================================

    @Test
    void approveApplication_whenInputIsNull_shouldThrowBusinessException() {

        // Act & Assert
        assertThrows(
                BusinessException.class,
                () -> adminApplicationReviewService.approveApplication(null));

        // No dependency should be accessed for invalid input.
        verifyNoInteractions(
                applicationReviewRepository,
                databaseSequenceService,
                userService);
    }

    @Test
    void approveApplication_whenServiceContextIsNull_shouldThrowBusinessException() {

        // Arrange
        IServiceInput<ApplicationApprovalDTO> input = new ServiceInput<>(new ApplicationApprovalDTO(), null);

        // Act & Assert
        assertThrows(
                BusinessException.class,
                () -> adminApplicationReviewService.approveApplication(input));

        verifyNoInteractions(
                applicationReviewRepository,
                databaseSequenceService,
                userService);
    }

    @Test
    void approveApplication_whenApprovalDTOIsNull_shouldThrowBusinessException() {

        // Arrange
        IServiceInput<ApplicationApprovalDTO> input = new ServiceInput<>(null, mock(IServiceContext.class));

        // Act & Assert
        assertThrows(
                BusinessException.class,
                () -> adminApplicationReviewService.approveApplication(input));

        verifyNoInteractions(
                applicationReviewRepository,
                databaseSequenceService,
                userService);
    }

    @Test
    void approveApplication_whenUserProfileIsNull_shouldThrowBusinessException() {

        // Arrange
        IServiceContext context = mock(IServiceContext.class);
        when(context.getUserProfile()).thenReturn(null);

        IServiceInput<ApplicationApprovalDTO> input = new ServiceInput<>(new ApplicationApprovalDTO(), context);

        // Act & Assert
        assertThrows(
                BusinessException.class,
                () -> adminApplicationReviewService.approveApplication(input));

        verifyNoInteractions(
                applicationReviewRepository,
                databaseSequenceService,
                userService);
    }

    @Test
    void approveApplication_whenReviewerUserNumberIsNull_shouldThrowBusinessException() {

        // Arrange
        IServiceContext context = mock(IServiceContext.class);
        UserProfile userProfile = mock(UserProfile.class);

        when(context.getUserProfile()).thenReturn(userProfile);
        when(userProfile.getUserNumber()).thenReturn(null);

        IServiceInput<ApplicationApprovalDTO> input = new ServiceInput<>(new ApplicationApprovalDTO(), context);

        // Act & Assert
        assertThrows(
                BusinessException.class,
                () -> adminApplicationReviewService.approveApplication(input));

        verifyNoInteractions(
                applicationReviewRepository,
                databaseSequenceService,
                userService);
    }

    @Test
    void approveApplication_whenReviewerUserNumberIsBlank_shouldThrowBusinessException() {

        // Arrange
        IServiceContext context = mock(IServiceContext.class);
        UserProfile userProfile = mock(UserProfile.class);

        when(context.getUserProfile()).thenReturn(userProfile);
        when(userProfile.getUserNumber()).thenReturn("   ");

        IServiceInput<ApplicationApprovalDTO> input = new ServiceInput<>(new ApplicationApprovalDTO(), context);

        // Act & Assert
        assertThrows(
                BusinessException.class,
                () -> adminApplicationReviewService.approveApplication(input));

        verifyNoInteractions(
                applicationReviewRepository,
                databaseSequenceService,
                userService);
    }

    @Test
    void approveApplication_whenApplicationNumberIsNull_shouldThrowBusinessException() {

        // Arrange
        IServiceContext context = mock(IServiceContext.class);
        UserProfile userProfile = mock(UserProfile.class);

        when(context.getUserProfile()).thenReturn(userProfile);
        when(userProfile.getUserNumber()).thenReturn("ADMIN001");

        ApplicationApprovalDTO approvalDTO = new ApplicationApprovalDTO();
        approvalDTO.setApplicationNumber(null);

        IServiceInput<ApplicationApprovalDTO> input = new ServiceInput<>(approvalDTO, context);

        // Act & Assert
        assertThrows(
                BusinessException.class,
                () -> adminApplicationReviewService.approveApplication(input));

        // Application lookup must not happen.
        verifyNoInteractions(
                applicationReviewRepository,
                databaseSequenceService,
                userService);
    }

    @Test
    void approveApplication_whenApplicationNumberIsBlank_shouldThrowBusinessException() {

        // Arrange
        IServiceContext context = mock(IServiceContext.class);
        UserProfile userProfile = mock(UserProfile.class);

        when(context.getUserProfile()).thenReturn(userProfile);
        when(userProfile.getUserNumber()).thenReturn("ADMIN001");

        ApplicationApprovalDTO approvalDTO = new ApplicationApprovalDTO();
        approvalDTO.setApplicationNumber("   ");

        IServiceInput<ApplicationApprovalDTO> input = new ServiceInput<>(approvalDTO, context);

        // Act & Assert
        assertThrows(
                BusinessException.class,
                () -> adminApplicationReviewService.approveApplication(input));

        // Application lookup must not happen.
        verifyNoInteractions(
                applicationReviewRepository,
                databaseSequenceService,
                userService);
    }

    @Test
    void approveApplication_whenApplicationDoesNotExist_shouldThrowBusinessException() {

        // Arrange
        IServiceContext context = mock(IServiceContext.class);
        UserProfile userProfile = mock(UserProfile.class);

        when(context.getUserProfile()).thenReturn(userProfile);
        when(userProfile.getUserNumber()).thenReturn("ADMIN001");

        ApplicationApprovalDTO approvalDTO = new ApplicationApprovalDTO();
        approvalDTO.setApplicationNumber("APP-1001");

        IServiceInput<ApplicationApprovalDTO> input = new ServiceInput<>(approvalDTO, context);

        when(applicationReviewRepository.findOne(any(Query.class)))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                BusinessException.class,
                () -> adminApplicationReviewService.approveApplication(input));

        // Role assignment must never happen.
        verifyNoInteractions(userService);
    }

    @Test
    void approveApplication_whenApplicationIsSubmitted_shouldThrowBusinessException() {

        // Arrange
        IServiceContext context = createAdminContext();

        ApplicationApprovalDTO approvalDTO = new ApplicationApprovalDTO();
        approvalDTO.setApplicationNumber("APP-1001");

        IServiceInput<ApplicationApprovalDTO> input = new ServiceInput<>(approvalDTO, context);

        ApplicationReviewEntity application = createApplication(ApplicationStatusConstant.SUBMITTED, true);

        when(applicationReviewRepository.findOne(any(Query.class)))
                .thenReturn(Optional.of(application));

        // Act & Assert
        assertThrows(
                BusinessException.class,
                () -> adminApplicationReviewService.approveApplication(input));

        verify(applicationReviewRepository, never()).transitionStatus(any());
        verifyNoInteractions(userService);
    }

    @Test
    void approveApplication_whenApplicationIsInactive_shouldThrowBusinessException() {

        // Arrange
        IServiceContext context = createAdminContext();

        ApplicationApprovalDTO approvalDTO = new ApplicationApprovalDTO();
        approvalDTO.setApplicationNumber("APP-1001");

        IServiceInput<ApplicationApprovalDTO> input = new ServiceInput<>(approvalDTO, context);

        ApplicationReviewEntity application = createApplication(ApplicationStatusConstant.UNDER_REVIEW, false);

        when(applicationReviewRepository.findOne(any(Query.class)))
                .thenReturn(Optional.of(application));

        // Act & Assert
        assertThrows(
                BusinessException.class,
                () -> adminApplicationReviewService.approveApplication(input));

        verify(applicationReviewRepository, never()).transitionStatus(any());
        verifyNoInteractions(userService);
    }

    private ApplicationReviewEntity createApplication(
            final ApplicationStatusConstant status,
            final boolean active) {

        return createApplication(
                status,
                active,
                ApplicationType.RESTAURANT);
    }

    private ApplicationReviewEntity createApplication(
            final ApplicationStatusConstant status,
            final boolean active,
            final ApplicationType applicationType) {

        ApplicationReviewEntity application = (ApplicationReviewEntity) ApplicationReviewEntity.create();

        application.setApplicationNumber("APP-1001");
        application.setApplicantUserNumber("USER001");
        application.setApplicationType(applicationType);
        application.setApplicationStatus(status);
        application.setActiveApplication(active);

        return application;
    }

    private IServiceContext createAdminContext() {

        IServiceContext context = mock(IServiceContext.class);
        UserProfile userProfile = mock(UserProfile.class);

        when(context.getUserProfile()).thenReturn(userProfile);
        when(userProfile.getUserNumber()).thenReturn("ADMIN001");

        return context;
    }

    @ParameterizedTest(name = "Should reject approval when application status is {0}")
    @EnumSource(value = ApplicationStatusConstant.class, names = { "UNDER_REVIEW",
            "SUBMITTED" }, mode = EnumSource.Mode.EXCLUDE)
    void approveApplication_whenApplicationHasInvalidStatus_shouldThrowBusinessException(
            final ApplicationStatusConstant status) {

        // Arrange
        IServiceContext context = createAdminContext();

        ApplicationApprovalDTO approvalDTO = new ApplicationApprovalDTO();
        approvalDTO.setApplicationNumber("APP-1001");

        IServiceInput<ApplicationApprovalDTO> input = new ServiceInput<>(approvalDTO, context);

        ApplicationReviewEntity application = createApplication(status, true);

        when(applicationReviewRepository.findOne(any(Query.class)))
                .thenReturn(Optional.of(application));

        // Act & Assert
        assertThrows(
                BusinessException.class,
                () -> adminApplicationReviewService.approveApplication(input));

        // No atomic transition or role assignment should happen.
        verify(applicationReviewRepository, never()).transitionStatus(any());
        verifyNoInteractions(userService);
    }

    @Test
    void approveApplication_whenRestaurantApplicationIsValid_shouldApproveAndAssignRestaurantOwnerRole() {

        assertSuccessfulApproval(
                ApplicationType.RESTAURANT,
                RoleType.RESTAURANT_OWNER,
                "Approved successfully",
                "Approved successfully");
    }

    @Test
    void approveApplication_whenDeliveryPartnerApplicationIsValid_shouldApproveAndAssignDeliveryPartnerRole() {

        assertSuccessfulApproval(
                ApplicationType.DELIVERY_PARTNER,
                RoleType.DELIVERY_PARTNER,
                "Approved successfully",
                "Approved successfully");
    }

    private void assertSuccessfulApproval(
            final ApplicationType applicationType,
            final RoleType expectedRole,
            final String remarks,
            final String expectedRemarks) {

        // Arrange
        IServiceContext context = createAdminContext();

        ApplicationApprovalDTO approvalDTO = new ApplicationApprovalDTO();
        approvalDTO.setApplicationNumber(" APP-1001 ");
        approvalDTO.setRemarks(remarks);

        IServiceInput<ApplicationApprovalDTO> input = new ServiceInput<>(approvalDTO, context);

        ApplicationReviewEntity currentApplication = createApplication(
                ApplicationStatusConstant.UNDER_REVIEW,
                true,
                applicationType);

        ApplicationReviewEntity updatedApplication = createApplication(
                ApplicationStatusConstant.APPROVED,
                false,
                applicationType);

        when(applicationReviewRepository.findOne(any(Query.class)))
                .thenReturn(Optional.of(currentApplication));

        when(applicationReviewRepository.transitionStatus(
                any(ApplicationStatusTransitionDTO.class)))
                .thenReturn(Optional.of(updatedApplication));

        // Act
        adminApplicationReviewService.approveApplication(input);

        // Assert: Atomic status transition
        ArgumentCaptor<ApplicationStatusTransitionDTO> transitionCaptor = ArgumentCaptor
                .forClass(ApplicationStatusTransitionDTO.class);

        verify(applicationReviewRepository).transitionStatus(
                transitionCaptor.capture());

        ApplicationStatusTransitionDTO transition = transitionCaptor.getValue();

        assertEquals("APP-1001", transition.getApplicationNumber());
        assertEquals(
                ApplicationStatusConstant.UNDER_REVIEW,
                transition.getExpectedStatus());
        assertEquals(
                ApplicationStatusConstant.APPROVED,
                transition.getTargetStatus());

        ApplicationReviewHistory history = transition.getReviewHistory();

        assertNotNull(history);
        assertEquals(ApplicationReviewActionConstant.APPROVED, history.getAction());
        assertEquals("ADMIN001", history.getPerformedByUserNumber());
        assertEquals(expectedRemarks, history.getRemarks());

        // Assert: Correct applicant receives the correct role.
        ArgumentCaptor<ServiceInput> roleInputCaptor = ArgumentCaptor.forClass(ServiceInput.class);

        verify(userService).assignApprovedRole(roleInputCaptor.capture());

        ServiceInput<?> roleInput = roleInputCaptor.getValue();

        UserRoleAssignmentDTO roleAssignment = (UserRoleAssignmentDTO) roleInput.getInput();

        assertEquals("USER001", roleAssignment.getUserNumber());
        assertEquals(expectedRole, roleAssignment.getRole());

        // Admin context must be preserved for auditing.
        assertSame(context, roleInput.getServiceContext());

        verifyNoInteractions(databaseSequenceService);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = { "", "   ", "  Reviewed and approved  " })
    void approveApplication_shouldNormalizeRemarksCorrectly(
            final String remarks) {

        String expectedRemarks = remarks == null || remarks.isBlank()
                ? null
                : remarks.trim();

        assertSuccessfulApproval(
                ApplicationType.RESTAURANT,
                RoleType.RESTAURANT_OWNER,
                remarks,
                expectedRemarks);
    }

    @Test
    void approveApplication_whenApplicationDisappearsDuringTransition_shouldThrowNotFoundException() {

        // Arrange
        IServiceContext context = createAdminContext();

        ApplicationApprovalDTO approvalDTO = new ApplicationApprovalDTO();
        approvalDTO.setApplicationNumber("APP-1001");

        IServiceInput<ApplicationApprovalDTO> input = new ServiceInput<>(approvalDTO, context);

        ApplicationReviewEntity application = createApplication(ApplicationStatusConstant.UNDER_REVIEW, true);

        when(applicationReviewRepository.findOne(any(Query.class)))
                .thenReturn(Optional.of(application), Optional.empty());

        when(applicationReviewRepository.transitionStatus(
                any(ApplicationStatusTransitionDTO.class)))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                BusinessException.class,
                () -> adminApplicationReviewService.approveApplication(input));

        verifyNoInteractions(userService);
    }

    @Test
    void approveApplication_whenApplicationStatusChangesConcurrently_shouldThrowInvalidTransitionException() {

        // Arrange
        IServiceContext context = createAdminContext();

        ApplicationApprovalDTO approvalDTO = new ApplicationApprovalDTO();
        approvalDTO.setApplicationNumber("APP-1001");

        IServiceInput<ApplicationApprovalDTO> input = new ServiceInput<>(approvalDTO, context);

        ApplicationReviewEntity currentApplication = createApplication(ApplicationStatusConstant.UNDER_REVIEW, true);

        ApplicationReviewEntity latestApplication = createApplication(ApplicationStatusConstant.APPROVED, false);

        when(applicationReviewRepository.findOne(any(Query.class)))
                .thenReturn(
                        Optional.of(currentApplication),
                        Optional.of(latestApplication));

        when(applicationReviewRepository.transitionStatus(
                any(ApplicationStatusTransitionDTO.class)))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                BusinessException.class,
                () -> adminApplicationReviewService.approveApplication(input));

        verifyNoInteractions(userService);
    }

    @Test
    void approveApplication_whenTransitionFailsButApplicationRemainsEligible_shouldThrowConcurrentModificationException() {

        // Arrange
        IServiceContext context = createAdminContext();

        ApplicationApprovalDTO approvalDTO = new ApplicationApprovalDTO();
        approvalDTO.setApplicationNumber("APP-1001");

        IServiceInput<ApplicationApprovalDTO> input = new ServiceInput<>(approvalDTO, context);

        ApplicationReviewEntity application = createApplication(ApplicationStatusConstant.UNDER_REVIEW, true);

        when(applicationReviewRepository.findOne(any(Query.class)))
                .thenReturn(
                        Optional.of(application),
                        Optional.of(application));

        when(applicationReviewRepository.transitionStatus(
                any(ApplicationStatusTransitionDTO.class)))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                BusinessException.class,
                () -> adminApplicationReviewService.approveApplication(input));

        verifyNoInteractions(userService);
    }

    @Test
    void approveApplication_whenRoleAssignmentFails_shouldPropagateException() {

        // Arrange
        IServiceContext context = createAdminContext();

        ApplicationApprovalDTO approvalDTO = new ApplicationApprovalDTO();
        approvalDTO.setApplicationNumber("APP-1001");

        IServiceInput<ApplicationApprovalDTO> input = new ServiceInput<>(approvalDTO, context);

        ApplicationReviewEntity currentApplication = createApplication(ApplicationStatusConstant.UNDER_REVIEW, true);

        ApplicationReviewEntity updatedApplication = createApplication(ApplicationStatusConstant.APPROVED, false);

        when(applicationReviewRepository.findOne(any(Query.class)))
                .thenReturn(Optional.of(currentApplication));

        when(applicationReviewRepository.transitionStatus(
                any(ApplicationStatusTransitionDTO.class)))
                .thenReturn(Optional.of(updatedApplication));

        doThrow(new RuntimeException("Role assignment failed"))
                .when(userService)
                .assignApprovedRole(any());

        // Act & Assert
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> adminApplicationReviewService.approveApplication(input));

        assertEquals("Role assignment failed", exception.getMessage());

        verify(applicationReviewRepository).transitionStatus(
                any(ApplicationStatusTransitionDTO.class));

        verify(userService).assignApprovedRole(any());
    }
}
