package com.example.tms.authService.repository;

import com.example.tms.authService.entity.StaffUser;
import com.example.tms.authService.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface StaffUserRepository extends JpaRepository<StaffUser, Long> {

    Optional<StaffUser> findByMatricule(String matricule);

    Optional<StaffUser> findByEmail(String email);

    boolean existsByMatricule(String matricule);

    boolean existsByEmail(String email);

    long countByRole(Role role);

    @Query("SELECT MAX(s.matricule) FROM staff s WHERE s.matricule LIKE CONCAT(:prefix, '-%')")
    Optional<String> findMaxMatriculeByPrefix(@Param("prefix") String prefix);
}
