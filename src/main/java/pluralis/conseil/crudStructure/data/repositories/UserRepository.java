package pluralis.conseil.crudStructure.data.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pluralis.conseil.crudStructure.data.entities.UserEntity;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long>, QuerydslPredicateExecutor<UserEntity> {
    UserEntity findByLoginEquals(String login);

    @Query("select u from UserEntity  u where u.login like  '%:name%'")
    UserEntity findLogin(@Param("name") String name);
}
