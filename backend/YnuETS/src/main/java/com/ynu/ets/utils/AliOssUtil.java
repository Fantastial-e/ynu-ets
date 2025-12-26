package com.ynu.ets.utils;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Component
public class AliOssUtil {

    @Value("${ets.oss.endpoint}")
    private String endpoint;

    @Value("${ets.oss.access-key-id}")
    private String accessKeyId;

    @Value("${ets.oss.access-key-secret}")
    private String accessKeySecret;

    @Value("${ets.oss.bucket-name}")
    private String bucketName;


    public String upload(MultipartFile file) throws IOException {

        InputStream inputStream = file.getInputStream();

        String originalFilename = file.getOriginalFilename();
        String fileName = UUID.randomUUID().toString() + originalFilename.substring(originalFilename.lastIndexOf("."));

        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        ossClient.putObject(bucketName, fileName, inputStream);

        ossClient.shutdown();

        return "https://" + bucketName + "." + endpoint + "/" + fileName;
    }
}