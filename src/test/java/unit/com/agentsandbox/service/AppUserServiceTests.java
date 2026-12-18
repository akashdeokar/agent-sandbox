package unit.com.agentsandbox.service;

import com.agentsandbox.entity.AppUser;
import com.agentsandbox.repository.AppUserRepository;
import com.agentsandbox.service.AppUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AppUserServiceTests {

    private AppUserRepository appUserRepository;
    private AppUserService appUserService;

    @BeforeEach
    void setUp() {
        appUserRepository = mock(AppUserRepository.class);
        appUserService = new AppUserService(appUserRepository);
    }

    @Test
    void findOrCreateUpdatesExistingUserProfile() {
        AppUser existingUser = spy(new AppUser(
                "google-123", "old@example.com", "Old Name"));
        when(appUserRepository.findByGoogleId("google-123"))
                .thenReturn(Optional.of(existingUser));

        AppUser result = appUserService.findOrCreate(
                "google-123", "new@example.com", "New Name");

        assertSame(existingUser, result);
        verify(existingUser).updateProfile("new@example.com", "New Name");
        verify(appUserRepository).findByGoogleId("google-123");
        verify(appUserRepository, never()).save(any(AppUser.class));
    }

    @Test
    void findOrCreateSavesNewUserWhenGoogleIdIsUnknown() {
        when(appUserRepository.findByGoogleId("google-456"))
                .thenReturn(Optional.empty());
        AppUser savedUser = new AppUser(
                "google-456", "user@example.com", "User");
        when(appUserRepository.save(any(AppUser.class))).thenReturn(savedUser);

        AppUser result = appUserService.findOrCreate(
                "google-456", "user@example.com", "User");

        ArgumentCaptor<AppUser> userCaptor = ArgumentCaptor.forClass(AppUser.class);
        verify(appUserRepository).findByGoogleId("google-456");
        verify(appUserRepository).save(userCaptor.capture());
        assertSame(savedUser, result);
        assertEquals("google-456",
                ReflectionTestUtils.getField(userCaptor.getValue(), "googleId"));
        assertEquals("user@example.com",
                ReflectionTestUtils.getField(userCaptor.getValue(), "email"));
        assertEquals("User",
                ReflectionTestUtils.getField(userCaptor.getValue(), "name"));
    }
}
