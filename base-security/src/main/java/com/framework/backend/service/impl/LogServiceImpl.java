package com.framework.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.framework.backend.common.MyBaseEntity;
import com.framework.backend.common.MyPage;
import com.framework.backend.mapper.LogMapper;
import com.framework.backend.model.entity.SecurityLog;
import com.framework.backend.service.LogService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author fucong
 * @description 角色服务实现类
 * @since 2025/6/26 13:48
 */
@Service
public class LogServiceImpl extends ServiceImpl<LogMapper, SecurityLog> implements LogService {

  @Override
  public MyPage<SecurityLog> pageList(SecurityLog log) {
    QueryWrapper<SecurityLog> queryWrapper = new QueryWrapper<>();
    queryWrapper
        .lambda()
        .eq(StringUtils.isNotBlank(log.getModule()), SecurityLog::getModule, log.getModule());
    queryWrapper
        .lambda()
        .like(StringUtils.isNotBlank(log.getContent()), SecurityLog::getContent, log.getContent());
    queryWrapper
        .lambda()
        .like(StringUtils.isNotBlank(log.getAccount()), SecurityLog::getAccount, log.getAccount());
    queryWrapper
        .lambda()
        .ge(log.getStartFromTime() != null, SecurityLog::getStartTime, log.getStartFromTime());
    queryWrapper
        .lambda()
        .le(log.getStartToTime() != null, SecurityLog::getStartTime, log.getStartToTime());
    queryWrapper
        .lambda()
        .orderByDesc(SecurityLog::getCreateTime);
    MyPage<SecurityLog> myPage = new MyPage<>(log.getCurrentPage(), log.getPageSize());
    return baseMapper.selectPage(myPage, queryWrapper);
  }

  @Override
  public Map<String, Long> getStatistics() {
    LocalDateTime startTime = LocalDate.now().minusDays(30).atStartOfDay();
    // 数据库按天统计
    List<Map<String, Object>> dbResult = baseMapper.selectMaps(new QueryWrapper<SecurityLog>()
            .select("DATE(create_time) as day, COUNT(*) as cnt")
            .ge("create_time", startTime)
            .groupBy("DATE(create_time)")
    );

    // 数据库结果转成 Map
    Map<String, Long> countMap = dbResult.stream()
            .collect(Collectors.toMap(
                    m -> m.get("day").toString(),
                    m -> Long.parseLong(m.get("cnt").toString())
            ));

    // 补齐 30 天，无数据为 0
    Map<String, Long> finalMap = new LinkedHashMap<>();
    LocalDate now = LocalDate.now();
    LocalDate startDay = now.minusDays(30);

    for (LocalDate d = startDay; !d.isAfter(now); d = d.plusDays(1)) {
      String dateStr = d.toString();
      finalMap.put(dateStr, countMap.getOrDefault(dateStr, 0L));
    }
    return finalMap;
  }
}
