package com.example.gpspringboot.model;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "report")
public class Report {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String type;
    @Column(nullable = false) private Long targetId;
    @Column(nullable = false) private String targetName;
    @Column(nullable = false) private Long reporterId;
    @Column(nullable = false) private String reporterName;
    @Column(nullable = false, columnDefinition = "TEXT") private String reason;
    @Column(nullable = false) private Integer status = 0;
    @Column private Date createTime = new Date();

    // 【新增】：申诉机制
    @Column(columnDefinition = "LONGTEXT") private String proofImage;
    @Column(columnDefinition = "TEXT") private String appealContent;
    @Column(columnDefinition = "LONGTEXT") private String appealImage;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Long getTargetId() { return targetId; }
    public void setTargetId(Long targetId) { this.targetId = targetId; }
    public String getTargetName() { return targetName; }
    public void setTargetName(String targetName) { this.targetName = targetName; }
    public Long getReporterId() { return reporterId; }
    public void setReporterId(Long reporterId) { this.reporterId = reporterId; }
    public String getReporterName() { return reporterName; }
    public void setReporterName(String reporterName) { this.reporterName = reporterName; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public String getProofImage() { return proofImage; }
    public void setProofImage(String proofImage) { this.proofImage = proofImage; }
    public String getAppealContent() { return appealContent; }
    public void setAppealContent(String appealContent) { this.appealContent = appealContent; }
    public String getAppealImage() { return appealImage; }
    public void setAppealImage(String appealImage) { this.appealImage = appealImage; }
}