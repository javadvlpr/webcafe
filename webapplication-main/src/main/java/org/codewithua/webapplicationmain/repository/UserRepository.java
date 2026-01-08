package org.codewithua.webapplicationmain.repository;

import org.codewithua.webapplicationmain.entity.User;
import org.codewithua.webapplicationmain.entity.enums.UserRole;
import org.codewithua.webapplicationmain.payload.projections.UserWithOrderProjections;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    @Query(nativeQuery = true, value = """
            SELECT *
            FROM users u
            ORDER BY u.created_at DESC
            offset :offset limit :limit ;
            """)
    List<User> findAllOrderByCreatedAtDesc(int offset, Integer limit);

    @Query(nativeQuery = true, value = """
            SELECT u.created_at, u.name, u.email, u.role, count(o.id) as total_orders, sum(o.total_price) as total_spent
            FROM users u
                     left join orders o on o.user_id = u.id
            group by u.created_at, u.name, u.email, u.role
            ORDER BY u.created_at DESC
            offset :offset limit :limit ;
            """)
    List<UserWithOrderProjections> findAllOrderByCreatedAtDescWithOrders(int offset, Integer limit);

    Optional<User> findUserByEmail(String email);

    Optional<User> findUserByEmailAndRole(String email, UserRole role);
}
