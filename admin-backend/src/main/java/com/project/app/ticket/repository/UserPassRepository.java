package com.project.app.ticket.repository;

import com.project.app.product.entity.SportType;
import com.project.app.ticket.entity.UserPass;
import com.project.app.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserPassRepository extends JpaRepository<UserPass, Long> {

    Optional<UserPass> findByUserAndSportType(User user, SportType sportType);

}

