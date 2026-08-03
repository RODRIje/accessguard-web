package com.tp.accessguard_web.config;

import com.tp.accessguard_web.model.Person;
import com.tp.accessguard_web.model.Role;
import com.tp.accessguard_web.model.SecurityUser;
import com.tp.accessguard_web.model.enums.PersonStatus;
import com.tp.accessguard_web.model.enums.RoleName;
import com.tp.accessguard_web.repository.PersonRepository;
import com.tp.accessguard_web.repository.RoleRepository;
import com.tp.accessguard_web.repository.SecurityUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SecurityDataInitializer implements CommandLineRunner{

    private final RoleRepository roleRepository;
    private final SecurityUserRepository securityUserRepository;
    private final PersonRepository personRepository;
    private final PasswordEncoder passwordEncoder;

    public SecurityDataInitializer(RoleRepository roleRepository,
                                   SecurityUserRepository securityUserRepository,
                                   PersonRepository personRepository,
                                   PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.securityUserRepository = securityUserRepository;
        this.personRepository = personRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {

        createRoleIfNotExist(RoleName.ROLE_ADMIN);
        createRoleIfNotExist(RoleName.ROLE_SUPERVISOR);

        createAdminUserIfNotExist();
        createSupervisorUserIfNotExists();

    }

    private void createRoleIfNotExist(RoleName roleName){
        if (roleRepository.findByName(roleName).isEmpty()){
            Role role = new Role();
            role.setName(roleName);

            roleRepository.save(role);
        }
    }

    private void createAdminUserIfNotExist(){
        if (securityUserRepository.findByUsername("admin").isPresent()){
            return;
        }

        Role adminRole = roleRepository
                .findByName(RoleName.ROLE_ADMIN)
                .orElseThrow();

        Role supervisorRole = roleRepository
                .findByName(RoleName.ROLE_SUPERVISOR)
                .orElseThrow();

        Person adminPerson = new Person();

        adminPerson.setFullName("Administrador");
        adminPerson.setBadgeId("BADGE-ADMIN-001");
        adminPerson.setDocumentId("000000000");
        adminPerson.setStatus(PersonStatus.ACTIVE);

        personRepository.save(adminPerson);

        SecurityUser admin = new SecurityUser();

        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setEnabled(true);
        admin.setPerson(adminPerson);

        admin.getRoles().add(adminRole);
        admin.getRoles().add(supervisorRole);

        securityUserRepository.save(admin);
    }

    private void createSupervisorUserIfNotExists(){
        if (securityUserRepository.findByUsername("supervisor").isPresent()){
            return;
        }

        Role supervisorRole = roleRepository
                .findByName(RoleName.ROLE_SUPERVISOR)
                .orElseThrow();

        Person supervisorPerson = new Person();

        supervisorPerson.setFullName("Supervisor");
        supervisorPerson.setBadgeId("BADGE-SUP-001");
        supervisorPerson.setDocumentId("0000001");
        supervisorPerson.setStatus(PersonStatus.ACTIVE);

        personRepository.save(supervisorPerson);

        SecurityUser supervisor = new SecurityUser();

        supervisor.setUsername("supervisor");
        supervisor.setPassword(passwordEncoder.encode("supervisor123"));
        supervisor.setEnabled(true);
        supervisor.setPerson(supervisorPerson);

        supervisor.getRoles().add(supervisorRole);

        securityUserRepository.save(supervisor);
    }
}
