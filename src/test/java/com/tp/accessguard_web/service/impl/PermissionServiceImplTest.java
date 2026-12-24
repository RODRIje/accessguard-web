package com.tp.accessguard_web.service.impl;

import com.tp.accessguard_web.dto.PermissionRequestDTO;
import com.tp.accessguard_web.dto.PermissionResponseDTO;
import com.tp.accessguard_web.exception.BadRequestException;
import com.tp.accessguard_web.exception.ResourceNotFoundException;
import com.tp.accessguard_web.model.Permission;
import com.tp.accessguard_web.model.Person;
import com.tp.accessguard_web.model.Sector;
import com.tp.accessguard_web.repository.PermissionRepository;
import com.tp.accessguard_web.repository.PersonRepository;
import com.tp.accessguard_web.repository.SectorRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PermissionServiceImplTest {

    @Mock
    private PermissionRepository permissionRepo;
    @Mock
    private PersonRepository personRepo;
    @Mock
    private SectorRepository sectorRepo;

    @InjectMocks
    private PermissionServiceImpl permissionService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldCreatePermissionSuccessfully() {
        // Arrange
        Person person = new Person();
        person.setId(1L);
        person.setFullName("Ana Perez");

        Sector sector = new Sector();
        sector.setId(2L);
        sector.setName("Laboratorio");

        PermissionRequestDTO request = new PermissionRequestDTO();
        request.setPersonId(person.getId());
        request.setSectorId(sector.getId());
        request.setValidFrom(LocalDateTime.of(2026, 9, 1, 8, 0));
        request.setValidTo(request.getValidFrom().plusDays(30));

        SecurityContextHolder.getContext().setAuthentication(
                new TestingAuthenticationToken("supervisor", null, "ROLE_SUPERVISOR"));

        when(personRepo.findById(person.getId())).thenReturn(Optional.of(person));
        when(sectorRepo.findById(sector.getId())).thenReturn(Optional.of(sector));
        when(permissionRepo.findValidPermission(eq(person.getId()), eq(sector.getId()),
                any(LocalDateTime.class))).thenReturn(Optional.empty());
        when(permissionRepo.save(any(Permission.class))).thenAnswer(invocation -> {
            Permission permission = invocation.getArgument(0);
            permission.setId(10L);
            return permission;
        });

        // Act
        PermissionResponseDTO response = permissionService.createPermission(request);

        // Assert
        ArgumentCaptor<Permission> captor = ArgumentCaptor.forClass(Permission.class);
        verify(permissionRepo).save(captor.capture());
        Permission saved = captor.getValue();
        assertEquals(person, saved.getPerson());
        assertEquals(sector, saved.getSector());
        assertEquals(request.getValidFrom(), saved.getValidFrom());
        assertEquals(request.getValidTo(), saved.getValidTo());
        assertEquals("supervisor", saved.getCreatedBy());

        assertEquals(10L, response.getId());
        assertEquals(person.getId(), response.getPersonId());
        assertEquals(person.getFullName(), response.getPersonName());
        assertEquals(sector.getId(), response.getSectorId());
        assertEquals(sector.getName(), response.getSectorName());
        assertEquals(request.getValidFrom(), response.getValidFrom());
        assertEquals(request.getValidTo(), response.getValidTo());
        assertEquals("supervisor", response.getCreatedBy());
    }

    @Test
    void shouldThrowExceptionWhenPersonNotFound() {
        // Arrange
        PermissionRequestDTO request = new PermissionRequestDTO();
        request.setPersonId(99L);
        request.setSectorId(2L);

        when(personRepo.findById(99L)).thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> permissionService.createPermission(request));

        // Assert
        assertEquals("Persona no encontrada", exception.getMessage());
        verify(permissionRepo, never()).save(any(Permission.class));
    }

    @Test
    void shouldThrowExceptionWhenSectorNotFound() {
        // Arrange
        Person person = new Person();
        person.setId(1L);

        PermissionRequestDTO request = new PermissionRequestDTO();
        request.setPersonId(person.getId());
        request.setSectorId(99L);

        when(personRepo.findById(person.getId())).thenReturn(Optional.of(person));
        when(sectorRepo.findById(99L)).thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> permissionService.createPermission(request));

        // Assert
        assertEquals("Sector no encontrado", exception.getMessage());
        verify(permissionRepo, never()).save(any(Permission.class));
    }

    @Test
    void shouldThrowExceptionWhenValidToIsBeforeValidFrom() {
        // Arrange
        Person person = new Person();
        person.setId(1L);
        Sector sector = new Sector();
        sector.setId(2L);

        LocalDateTime validFrom = LocalDateTime.of(2026, 9, 1, 8, 0);
        PermissionRequestDTO request = new PermissionRequestDTO();
        request.setPersonId(person.getId());
        request.setSectorId(sector.getId());
        request.setValidFrom(validFrom);
        request.setValidTo(validFrom.minusMinutes(1));

        when(personRepo.findById(person.getId())).thenReturn(Optional.of(person));
        when(sectorRepo.findById(sector.getId())).thenReturn(Optional.of(sector));

        // Act
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> permissionService.createPermission(request));

        // Assert
        assertEquals("La fecha de vencimiento no puede ser anterior a la fecha de inicio",
                exception.getMessage());
        verify(permissionRepo, never()).save(any(Permission.class));
    }

    @Test
    void shouldThrowExceptionWhenActivePermissionExists() {
        // Arrange
        Person person = new Person();
        person.setId(1L);
        Sector sector = new Sector();
        sector.setId(2L);

        LocalDateTime validFrom = LocalDateTime.of(2026, 9, 1, 8, 0);
        PermissionRequestDTO request = new PermissionRequestDTO();
        request.setPersonId(person.getId());
        request.setSectorId(sector.getId());
        request.setValidFrom(validFrom);
        request.setValidTo(validFrom.plusDays(30));

        Permission existingPermission = new Permission();
        existingPermission.setPerson(person);
        existingPermission.setSector(sector);

        when(personRepo.findById(person.getId())).thenReturn(Optional.of(person));
        when(sectorRepo.findById(sector.getId())).thenReturn(Optional.of(sector));
        when(permissionRepo.findValidPermission(
                eq(person.getId()), eq(sector.getId()), any(LocalDateTime.class)))
                .thenReturn(Optional.of(existingPermission));

        // Act
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> permissionService.createPermission(request));

        // Assert
        assertEquals("Ya existe un permiso vigente para esta persona en este sector",
                exception.getMessage());
        verify(permissionRepo, never()).save(any(Permission.class));
    }

    @Test
    void shouldUseCurrentDateWhenValidFromIsNull() {
        // Arrange
        Person person = new Person();
        person.setId(1L);
        Sector sector = new Sector();
        sector.setId(2L);

        PermissionRequestDTO request = new PermissionRequestDTO();
        request.setPersonId(person.getId());
        request.setSectorId(sector.getId());
        request.setValidFrom(null);
        request.setValidTo(LocalDateTime.now().plusDays(30));

        SecurityContextHolder.getContext().setAuthentication(
                new TestingAuthenticationToken("supervisor", null, "ROLE_SUPERVISOR"));

        when(personRepo.findById(person.getId())).thenReturn(Optional.of(person));
        when(sectorRepo.findById(sector.getId())).thenReturn(Optional.of(sector));
        when(permissionRepo.findValidPermission(
                eq(person.getId()), eq(sector.getId()), any(LocalDateTime.class)))
                .thenReturn(Optional.empty());
        when(permissionRepo.save(any(Permission.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        LocalDateTime before = LocalDateTime.now();
        PermissionResponseDTO response = permissionService.createPermission(request);
        LocalDateTime after = LocalDateTime.now();

        // Assert
        ArgumentCaptor<Permission> captor = ArgumentCaptor.forClass(Permission.class);
        verify(permissionRepo).save(captor.capture());
        LocalDateTime validFrom = captor.getValue().getValidFrom();

        assertNotNull(validFrom);
        assertTrue(!validFrom.isBefore(before) && !validFrom.isAfter(after),
                () -> "Expected validFrom between " + before + " and " + after + ", got " + validFrom);
        assertEquals(validFrom, response.getValidFrom());
    }
}
