package com.project.app.user.entity; // 패키지 변경

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data  // @Getter, @Setter, @ToString, @EqualsAndHashCode, @RequiredArgsConstructor 포함
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "USER")
public class User {
	@Id
    @Column(name = "user_id", nullable = false, unique = true, length = 50)
    private String userId;
    
	@Column(name = "email", nullable = false, length = 255)
    private String email;
	
    @Column(name = "user_name", nullable = false, length = 100)
    private String userName;
    
    @Column(name = "password", nullable = false, length = 255)
    private String password;
    
    @Column(name = "phone_number", nullable = true, length = 20)
    private String phoneNumber;
    
    @Column(name = "role", nullable = false, length = 50)
    private String role = "USER";
    
    @Column(name = "cash_point", nullable = false)
    private Integer cashPoint = 0;
    
    @Column(name = "grade_point", nullable = false)
    private Integer gradePoint = 0;
    
    @Column(name = "is_active", nullable = false, columnDefinition = "TINYINT")
    private boolean isActive = true;
    
    @Column(name = "agree_at", nullable = false, columnDefinition = "TIMESTAMP")
    private LocalDateTime agreeAt;
    
    @Column
    private String auth;
    
    public User(String userId, String password, String userName) {
        this.userId = userId;
        this.password = password;
        this.userName = userName;
    }
}