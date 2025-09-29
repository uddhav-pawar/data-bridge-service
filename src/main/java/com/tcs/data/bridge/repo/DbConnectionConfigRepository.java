package com.tcs.data.bridge.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tcs.data.bridge.entities.DbConnectionConfig;

public interface DbConnectionConfigRepository extends JpaRepository<DbConnectionConfig, Long> {
}