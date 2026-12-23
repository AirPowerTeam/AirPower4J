package cn.hamm.airpower.api.curd;

import cn.hamm.airpower.core.common.IEntity;
import cn.hamm.airpower.core.common.Meta;
import cn.hamm.airpower.core.common.ReadOnly;
import cn.hamm.airpower.core.common.RootModel;
import cn.hamm.airpower.core.exception.ServiceException;
import cn.hamm.airpower.core.export.Export;
import cn.hamm.airpower.core.reflect.Description;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;

import static cn.hamm.airpower.api.curd.ICurdAction.WhenIdRequired;
import static jakarta.persistence.GenerationType.IDENTITY;

/**
 * <h2>实体基类</h2>
 *
 * @param <E> 实体类型
 * @author Hamm.cn
 * @apiNote 提供主键、创建时间、修改时间、禁用标记四个公共字段，子类无需重复声明
 * @apiNote {@code createTime} / {@code updateTime} 均为毫秒时间戳
 */
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@MappedSuperclass
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
@DynamicInsert
@DynamicUpdate
@Description("实体")
@Slf4j
@SuppressWarnings("unchecked")
public class CurdEntity<E extends CurdEntity<E>> extends RootModel
        implements Serializable, IEntity<E> {
    /**
     * 主键字段名
     */
    public static final String STRING_ID = "id";

    /**
     * 创建时间字段名
     */
    public static final String STRING_CREATE_TIME = "createTime";

    @Description("ID")
    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(nullable = false, columnDefinition = "bigint UNSIGNED comment 'ID'")
    @Min(value = 0, message = "ID必须大于{value}")
    @Export(value = Export.Type.NUMBER, sort = 99)
    @NotNull(groups = {ICurdAction.WhenUpdate.class, WhenIdRequired.class}, message = "ID 不能为空")
    @Meta
    private Long id;

    @Description("是否禁用")
    @ReadOnly
    @Column(columnDefinition = "tinyint(1) default 0 comment '是否禁用'")
    @Export(value = Export.Type.BOOLEAN, sort = -77)
    private Boolean isDisabled;

    @Description("创建时间")
    @ReadOnly
    @Column(columnDefinition = "bigint UNSIGNED default 0 comment '创建时间'")
    @Export(value = Export.Type.DATETIME, sort = -88)
    private Long createTime;

    @Description("修改时间")
    @ReadOnly
    @Column(columnDefinition = "bigint UNSIGNED default 0 comment '修改时间'")
    @Export(value = Export.Type.DATETIME, sort = -99)
    private Long updateTime;

    /**
     * 设置 ID
     *
     * @param id ID
     * @return 实体
     */
    @Override
    public E setId(Long id) {
        this.id = id;
        return (E) this;
    }

    /**
     * 设置是否禁用
     *
     * @param isDisabled 禁用
     * @return 实体
     */
    public E setIsDisabled(Boolean isDisabled) {
        this.isDisabled = isDisabled;
        return (E) this;
    }

    /**
     * 设置创建时间
     *
     * @param createTime 创建时间
     * @return 实体
     */
    public E setCreateTime(Long createTime) {
        this.createTime = createTime;
        return (E) this;
    }

    /**
     * 设置更新时间
     *
     * @param updateTime 更新时间
     * @return 实体
     */
    public E setUpdateTime(Long updateTime) {
        this.updateTime = updateTime;
        return (E) this;
    }

    /**
     * 复制一个只包含 ID 的实体
     *
     * @return 只复制 ID 的实体
     * @apiNote 用于 {@code repository.deleteById()} 等只需主键的场景；
     * 子类必须保留无参构造，否则反射实例化会失败
     */
    public final @org.jetbrains.annotations.NotNull E copyOnlyId() {
        try {
            E target = (E) getClass().getConstructor().newInstance();
            return target.setId(getId());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ServiceException("复制单 ID 实体失败，" + e.getMessage());
        }
    }

    /**
     * 复制一个新实体
     *
     * @return 返回实例
     * @apiNote 浅拷贝，集合等引用类型仍与原实体共享；子类必须保留无参构造
     */
    public final @org.jetbrains.annotations.NotNull E copy() {
        try {
            E target = (E) getClass().getConstructor().newInstance();
            BeanUtils.copyProperties(this, target);
            return target;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ServiceException("复制新实体失败，" + e.getMessage());
        }
    }
}
