package cn.hamm.airpower.api.export;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * <h2>文件导出配置文件</h2>
 *
 * @author Hamm.cn
 */
@Data
@Configuration
@ConfigurationProperties("airpower.api.export")
public class ExportConfig {
    /**
     * 导出文件根路径，默认系统临时目录 {@code /tmp}
     *
     * @apiNote 实际文件落在 {@code 根路径/日期/文件名} 下，日期目录由生成时自动推导；
     * 显式置空字符串时导出会报错
     */
    private String exportPath = "/tmp";
}
