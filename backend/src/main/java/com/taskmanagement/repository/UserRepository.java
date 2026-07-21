package com.taskmanagement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.taskmanagement.entity.Role;
import com.taskmanagement.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

	Optional<User> findByUsername(String username);

	boolean existsByUsername(String username);

	boolean existsByEmail(String email);

	boolean existsByEmailAndIdNot(String email, Long id);

	List<User> findByActiveTrueOrderByNameAsc();

	@Query("""
			select u from User u
			where (:search is null
					or lower(u.name) like lower(concat('%', :search, '%'))
					or lower(u.username) like lower(concat('%', :search, '%')))
				and (:role is null or u.role = :role)
				and (:active is null or u.active = :active)
			order by u.name
			""")
	List<User> search(@Param("search") String search, @Param("role") Role role, @Param("active") Boolean active);
}
