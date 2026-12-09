package com.framework.backend.attachment.service.impl;

import com.framework.backend.attachment.entity.Attachment;
import com.framework.backend.attachment.service.AttachmentService;
import com.framework.backend.attachment.service.FileOperator;
import com.framework.backend.attachment.utils.AttachmentPathUtils;
import com.framework.backend.attachment.utils.MinIoUtils;
import com.framework.backend.common.exception.BusinessException;
import jakarta.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author fucong
 * @description To do
 * @since 2025/10/11 15:03
 */
@Service
@Slf4j
public class MinIoFileOperator implements FileOperator {

  @Autowired private MinIoUtils minioUtils;
  @Autowired private AttachmentService attachmentService;

  @Value("${minio.endpoint}")
  private String endpoint;

  @Value("${minio.bucketName}")
  private String bucketName;

  final String storageMode = "minio";

  @Override
  public String upload(MultipartFile file, String directory) {
    String originalFilename = file.getOriginalFilename();
    if (StringUtils.isEmpty(originalFilename)) {
      throw new BusinessException("文件名称不存在！");
    }
    String relativeDirectory = AttachmentPathUtils.normalizeDirectory(directory);
    String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
    String newFileName = UUID.randomUUID() + extension;
    String objectName =
        StringUtils.isNotBlank(relativeDirectory)
            ? relativeDirectory + "/" + newFileName
            : newFileName;
    minioUtils.uploadFile(file, bucketName, objectName);
    String path = endpoint + "/" + bucketName + "/" + objectName;
    Attachment attachment = new Attachment();
    attachment.setName(newFileName);
    attachment.setOriginName(originalFilename);
    attachment.setFileSize(file.getSize());
    attachment.setStorageMode(storageMode);
    attachment.setFullPath(path);
    attachmentService.save(attachment);
    return attachment.getId();
  }

  @Override
  public void download(String attachmentId, HttpServletResponse response) {
    if (StringUtils.isEmpty(attachmentId)) {
      throw new BusinessException("附件 ID 不能为空");
    }

    // 根据 attachmentId 查询附件信息
    Attachment attachment = attachmentService.getById(attachmentId);
    if (null == attachment) {
      throw new BusinessException("附件不存在");
    }

    // 从完整路径中提取文件名
    String fullPath = attachment.getFullPath();
    if (StringUtils.isEmpty(fullPath)) {
      throw new BusinessException("附件路径不存在");
    }

    // 从 fullPath (endpoint/bucket/objectName) 解析 objectName，支持带目录前缀
    String pathPrefix = endpoint + "/" + bucketName + "/";
    String objectName;
    if (fullPath.startsWith(pathPrefix)) {
      objectName = fullPath.substring(pathPrefix.length());
    } else if (fullPath.contains(bucketName + "/")) {
      objectName = fullPath.substring(fullPath.indexOf(bucketName + "/") + bucketName.length() + 1);
    } else {
      objectName = fullPath.substring(fullPath.lastIndexOf("/") + 1);
    }
    if (StringUtils.isEmpty(objectName)) {
      throw new BusinessException("附件路径格式错误！");
    }

    try {
      response.reset();
      response.setHeader(
          "Content-Disposition",
          "attachment;filename="
              + URLEncoder.encode(attachment.getOriginName(), StandardCharsets.UTF_8));
      response.setContentType("application/octet-stream");
      response.setCharacterEncoding("UTF-8");

      minioUtils.fileDownload(objectName, bucketName, response);
    } catch (Exception e) {
      log.error("下载文件失败：{}", e.getMessage());
      throw new BusinessException("下载文件失败：" + e.getMessage());
    }
  }
}
