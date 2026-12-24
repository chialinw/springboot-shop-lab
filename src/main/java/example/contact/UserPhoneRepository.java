package example.contact;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserPhoneRepository extends JpaRepository<UserPhone, Long> {

    List<UserPhone> findByUserIdOrderByIdAsc(Long userId);
}
