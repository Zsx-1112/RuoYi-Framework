package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.AiExportFile;

/**
 * AI 结果服务端导出服务。
 *
 * <p>导出文件在服务端生成，权益校验与文件生成在同一次请求内完成，
 * 避免此前「只校验一次、文件由前端拼装」导致的绕过。</p>
 *
 * @author ruoyi
 */
public interface IAiExportService {

    /**
     * 导出教案。
     *
     * @param userId   用户ID
     * @param recordId 教案记录ID
     * @param format   文件格式：doc（Word 可直接打开的 HTML）或 txt
     * @return 导出文件
     */
    AiExportFile exportLesson(Long userId, Long recordId, String format);

    /**
     * 导出题目。
     *
     * @param userId   用户ID
     * @param recordId 出题记录ID
     * @param template 模板：teacher（含答案与解析）/ student（仅题干与选项）
     * @param format   文件格式：doc 或 txt
     * @return 导出文件
     */
    AiExportFile exportQuestion(Long userId, Long recordId, String template, String format);

    /**
     * 导出作文批改报告。
     *
     * @param userId   用户ID
     * @param recordId 作文记录ID
     * @param template 模板：teacher（教师版批改报告）/ parent（家长版成长报告）
     * @param format   文件格式：doc 或 txt
     * @return 导出文件
     */
    AiExportFile exportEssay(Long userId, Long recordId, String template, String format);
}
