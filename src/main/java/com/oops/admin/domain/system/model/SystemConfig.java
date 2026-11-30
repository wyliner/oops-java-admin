package com.oops.admin.domain.system.model;

import com.oops.admin.domain.shared.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * 系统配置实体
 *
 * <p>该表只有 {@code updated_at}，没有 {@code created_at}，因此直接继承 {@link BaseEntity}
 * 并通过 {@link LastModifiedDate} 单独启用更新时间自动填充。
 */
@Getter
@Setter
@Entity
@Table(name = "system_config")
@EntityListeners(AuditingEntityListener.class)
public class SystemConfig extends BaseEntity {

    @Column(name = "config_key", nullable = false, unique = true, length = 128)
    private String configKey;

    @Column(name = "config_value", columnDefinition = "TEXT")
    private String configValue;

    /** 值类型：string/int/bool/json */
    @Column(name = "value_type", nullable = false, length = 16)
    private String valueType = "string";

    @Column(columnDefinition = "TEXT")
    private String description;

    /** 是否加密存储：0=否，1=是 */
    @Column(name = "is_encrypted", nullable = false)
    private Integer isEncrypted = 0;

    /** 最后修改人 ID */
    @Column(name = "updated_by")
    private Long updatedBy;

    /** 最后更新时间（毫秒），由 JPA Auditing 自动填充 */
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Long updatedAt;
}

