package com.tp.accessguard_web.config;

import com.tp.accessguard_web.model.Role;
import com.tp.accessguard_web.model.SecurityUser;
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

    }

    private void createRoleIfNotExist(RoleName roleName){
        if (roleRepository.findByName(roleName).isEmpty()){
            Role role = new Role();
            role.setName(roleName);

            roleRepository.save(role);
        }
    }
}
