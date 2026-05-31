package com.example.jwtdemo.mapper;

import java.util.List;
import java.util.Optional;

import com.example.jwtdemo.entity.Role;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface RoleMapper {

    @Select("""
            SELECT r.*
            FROM roles r
            INNER JOIN user_roles ur ON r.id = ur.role_id
            WHERE ur.user_id = #{userId}
            ORDER BY r.id
            """)
    List<Role> findRolesByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM roles WHERE name = #{name}")
    Optional<Role> findByName(@Param("name") String name);

    @Select("SELECT * FROM roles ORDER BY id")
    List<Role> findAll();

    @Insert("INSERT INTO roles (name, description) VALUES (#{name}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertRole(Role role);
}
