package io.github.abhif22.fintech.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import io.github.abhif22.fintech.demo.entity.Account;
import jakarta.persistence.LockModeType;

public interface AccountRepository extends JpaRepository<Account, Long> {

    /*
     * The way PESSIMISTIC_WRITE works under the hood is by using FOR UPDATE
     * Statement to lock that individual row
     * 
     * SELECT available_seats from concerts WHERE concert_id='theWeeknd' FOR UPDATE;
     * 
     * UPDATE available_seats = available_seats-1 WHERE concert_id='theWeeknd';
     * 
     * INSERT INTO TICKETS
     * 
     */

    // For pessimistic locking
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.id = :id")
    Optional<Account> findByIdForUpdate(@Param("id") Long id);

    // For optimistic locking
    @Lock(LockModeType.OPTIMISTIC)
    @Query("SELECT a FROM Account a WHERE a.id = :id")
    Optional<Account> findByIdWithOptimisticLock(@Param("id") Long id);
}
