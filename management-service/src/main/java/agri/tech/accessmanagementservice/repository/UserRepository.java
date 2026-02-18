package agri.tech.accessmanagementservice.repository;

import agri.tech.accessmanagementservice.entities.AppUsers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<AppUsers, UUID> {

    Optional<AppUsers> findByUsername(String username);

    Optional<AppUsers> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
