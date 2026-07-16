package com.linxian.demo;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Demo 仓储。JpaRepository 提供零样板 CRUD，骨架阶段无需自定义查询。
 */
public interface DemoRepository extends JpaRepository<Demo, Long> {
}
