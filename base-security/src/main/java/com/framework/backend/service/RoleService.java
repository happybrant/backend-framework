package com.framework.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.framework.backend.model.entity.Role;
import java.util.List;
import java.util.Map;

/**
 * @author fucong
 * @description 角色服务接口
 * @since 2025/6/26 13:47
 */
public interface RoleService extends IService<Role> {
  /**
   * 根基用户id获取角色code列表
   *
   * @param userId
   * @return
   */
  List<String> getByUserId(String userId);

  /**
   * 根据用户id列表批量获取角色code映射
   *
   * @param userIds
   * @return key: userId, value: 角色code列表
   */
  Map<String, List<String>> getByUserIds(List<String> userIds);

  /**
   * 添加角色
   *
   * @param role
   */
  void addRole(Role role);

  /**
   * 修改角色
   *
   * @param role
   */
  void updateRole(Role role);

  /**
   * 根据角色id批量删除角色
   *
   * @param ids
   */
  void removeRoleByIds(List<String> ids);

  /**
   * 启用角色
   *
   * @param role
   */
  void enableRole(Role role);

  /**
   * 停用角色
   *
   * @param role
   */
  void disableRole(Role role);
}