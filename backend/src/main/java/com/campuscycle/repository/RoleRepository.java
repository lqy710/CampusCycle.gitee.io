package com.campuscycle.repository;

import com.campuscycle.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 角色数据访问接口
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * 根据角色编码查询角色
     * @param code 角色编码
     * @return 角色对象
     */
    Role findByCode(String code);

    /**
     * 根据状态查询角色
     * @param status 状态（0:禁用, 1:启用）
     * @return 角色列表
     */
    List<Role> findByStatus(Integer status);

    /**
     * 查询所有启用的角色
     * @return 角色列表
     */
    @Query("select r from Role r where r.status = 1 order by r.id asc")
    List<Role> findAllEnabledRoles();
}