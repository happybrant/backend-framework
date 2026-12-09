package com.framework.backend.attachment.utils;

import com.framework.backend.common.exception.BusinessException;
import org.apache.commons.lang3.StringUtils;

/**
 * @author fucong
 * @description 附件路径工具
 * @since 2025/12/7
 */
public final class AttachmentPathUtils {

  private AttachmentPathUtils() {}

  /**
   * 规范化相对目录：去除首尾分隔符，统一为 /，并校验非法路径
   *
   * @param directory 原始目录参数，可为空
   * @return 规范化后的相对目录；为空则返回 null
   */
  public static String normalizeDirectory(String directory) {
    if (StringUtils.isBlank(directory)) {
      return null;
    }
    String normalized = directory.replace('\\', '/').trim();
    while (normalized.startsWith("/")) {
      normalized = normalized.substring(1);
    }
    while (normalized.endsWith("/")) {
      normalized = normalized.substring(0, normalized.length() - 1);
    }
    if (StringUtils.isBlank(normalized) || normalized.contains("..")) {
      throw new BusinessException("目录路径非法！");
    }
    return normalized;
  }
}
