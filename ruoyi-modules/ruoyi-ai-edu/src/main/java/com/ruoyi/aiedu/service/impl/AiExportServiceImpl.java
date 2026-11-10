package com.ruoyi.aiedu.service.impl;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ruoyi.aiedu.domain.AiExportFile;
import com.ruoyi.aiedu.domain.vo.AiEssayProblemVO;
import com.ruoyi.aiedu.domain.vo.AiEssayResultVO;
import com.ruoyi.aiedu.domain.vo.AiLessonGenerateVO;
import com.ruoyi.aiedu.domain.vo.AiLessonProcessVO;
import com.ruoyi.aiedu.domain.vo.AiQuestionGenerateVO;
import com.ruoyi.aiedu.domain.vo.AiQuestionItemVO;
import com.ruoyi.aiedu.service.IAiEntitlementService;
import com.ruoyi.aiedu.service.IAiEssayService;
import com.ruoyi.aiedu.service.IAiExportService;
import com.ruoyi.aiedu.service.IAiLessonService;
import com.ruoyi.aiedu.service.IAiQuestionService;
import com.ruoyi.aiedu.util.AiEduUtils;

/**
 * AI 结果服务端导出实现。
 *
 * <p>doc 格式输出为带 UTF-8 声明的 HTML，Word 可直接打开并保留标题层级；
 * txt 格式供小程序等不便处理富文本的终端使用。两种格式内容完全一致。</p>
 *
 * @author ruoyi
 */
@Service
public class AiExportServiceImpl implements IAiExportService {
    private static final String FORMAT_TXT = "txt";
    private static final String TEMPLATE_STUDENT = "student";
    private static final String TEMPLATE_PARENT = "parent";
    private static final String RIGHT_EXPORT_QUESTION = "EXPORT_QUESTION";
    private static final String RIGHT_EXPORT_ESSAY = "EXPORT_ESSAY";
    private static final String CONTENT_TYPE_DOC = "application/msword;charset=UTF-8";
    private static final String CONTENT_TYPE_TXT = "text/plain;charset=UTF-8";
    private static final int MAX_FILE_NAME_LENGTH = 80;

    @Autowired
    private IAiLessonService lessonService;

    @Autowired
    private IAiQuestionService questionService;

    @Autowired
    private IAiEssayService essayService;

    @Autowired
    private IAiEntitlementService aiEntitlementService;

    /**
     * 导出教案。
     */
    @Override
    public AiExportFile exportLesson(Long userId, Long recordId, String format) {
        AiLessonGenerateVO lesson = lessonService.detail(userId, recordId);
        Doc doc = new Doc(defaultIfBlank(lesson.getTitle(), "教案"));
        doc.addMeta(join(lesson.getGrade(), lesson.getSubject(),
                lesson.getDuration() == null ? null : lesson.getDuration() + "分钟", lesson.getStyle()));
        if (Boolean.TRUE.equals(lesson.getDegraded())) {
            doc.addNote(defaultIfBlank(lesson.getDegradedReason(), "本教案由内置模板生成，非模型真实产出。"));
        }
        doc.addSection("一、教学目标", numbered(lesson.getObjectives()));
        doc.addSection("二、重点难点", numbered(lesson.getKeyPoints()));
        doc.addSection("三、课堂流程", numberedProcess(lesson.getProcess()));
        doc.addSection("四、课后任务", numbered(lesson.getHomework()));
        return build(doc, defaultIfBlank(lesson.getLessonTitle(), "教案"), format);
    }

    /**
     * 导出题目。
     */
    @Override
    public AiExportFile exportQuestion(Long userId, Long recordId, String template, String format) {
        AiQuestionGenerateVO question = questionService.detail(userId, recordId);
        aiEntitlementService.checkExportRight(userId, RIGHT_EXPORT_QUESTION);
        boolean studentVersion = TEMPLATE_STUDENT.equalsIgnoreCase(trim(template));
        String title = join(question.getGrade(), question.getSubject(), question.getTitle());
        Doc doc = new Doc(defaultIfBlank(title, "题单"));
        List<AiQuestionItemVO> items = question.getQuestions() == null ? new ArrayList<>() : question.getQuestions();
        if (items.isEmpty()) {
            doc.addSection("题目", new ArrayList<>());
        }
        for (int i = 0; i < items.size(); i++) {
            AiQuestionItemVO item = items.get(i);
            List<String> lines = new ArrayList<>();
            lines.add("[" + defaultIfBlank(item.getType(), "题目") + "] " + defaultIfBlank(item.getContent(), "-"));
            if (item.getOptions() != null) {
                for (String option : item.getOptions()) {
                    if (StringUtils.hasText(option)) {
                        lines.add(option);
                    }
                }
            }
            if (!studentVersion) {
                lines.add("答案：" + defaultIfBlank(item.getAnswer(), "-"));
                lines.add("解析：" + defaultIfBlank(item.getAnalysis(), "-"));
            }
            doc.addSection((i + 1) + ".", lines);
        }
        String fileName = join(question.getGrade(), question.getSubject(),
                studentVersion ? "学生版题单" : "教师版题单");
        return build(doc, defaultIfBlank(fileName, "题单"), format);
    }

    /**
     * 导出作文批改报告。
     */
    @Override
    public AiExportFile exportEssay(Long userId, Long recordId, String template, String format) {
        AiEssayResultVO essay = essayService.detail(userId, recordId);
        aiEntitlementService.checkExportRight(userId, RIGHT_EXPORT_ESSAY);
        boolean parentVersion = TEMPLATE_PARENT.equalsIgnoreCase(trim(template));
        String studentName = defaultIfBlank(essay.getName(), "未命名学生");
        Doc doc = new Doc(parentVersion ? studentName + "-家长版成长报告" : studentName + "-教师版批改报告");
        doc.addMeta(join(studentName, essay.getGrade(), essay.getType()));
        if (Boolean.TRUE.equals(essay.getDegraded())) {
            doc.addNote(defaultIfBlank(essay.getDegradedReason(), "本次评分由规则算法生成，非模型真实评分。"));
        }
        int total = essay.getTotal() == null ? 0 : essay.getTotal();
        if (parentVersion) {
            doc.addSection("综合评价", numbered(Collections.singletonList("本次作文综合得分：" + total + "分")));
            doc.addSection("亮点表现", numbered(Collections.singletonList(
                    defaultIfBlank(essay.getHighlights(), "整体表现稳定，继续保持。"))));
            List<String> growth = new ArrayList<>();
            if (essay.getProblems() != null) {
                for (AiEssayProblemVO problem : essay.getProblems()) {
                    growth.add(defaultIfBlank(problem.getFix(), problem.getIssue()));
                }
            }
            doc.addSection("成长建议", numbered(growth));
            doc.addSection("老师建议", numbered(Collections.singletonList(
                    defaultIfBlank(essay.getSuggestion(), "-"))));
        } else {
            List<String> detail = new ArrayList<>();
            detail.add("总分：" + total + "分");
            if (essay.getDetail() != null) {
                detail.add("内容与主题：" + value(essay.getDetail().getContent()) + "/40");
                detail.add("语言表达：" + value(essay.getDetail().getLanguage()) + "/40");
                detail.add("结构布局：" + value(essay.getDetail().getStructure()) + "/20");
            }
            doc.addSection("一、分项得分", numbered(detail));
            List<String> problems = new ArrayList<>();
            if (essay.getProblems() != null) {
                for (AiEssayProblemVO problem : essay.getProblems()) {
                    problems.add("[" + defaultIfBlank(problem.getPos(), "全文") + "] "
                            + defaultIfBlank(problem.getType(), "问题") + "：" + defaultIfBlank(problem.getIssue(), "-")
                            + "；建议：" + defaultIfBlank(problem.getFix(), "-"));
                }
            }
            doc.addSection("二、问题与建议", numbered(problems));
            doc.addSection("三、亮点", numbered(Collections.singletonList(
                    defaultIfBlank(essay.getHighlights(), "-"))));
            doc.addSection("四、总体建议", numbered(Collections.singletonList(
                    defaultIfBlank(essay.getSuggestion(), "-"))));
        }
        return build(doc, doc.title, format);
    }

    /**
     * 按格式生成导出文件。
     */
    private AiExportFile build(Doc doc, String baseName, String format) {
        boolean txt = FORMAT_TXT.equalsIgnoreCase(trim(format));
        String fileName = buildFileName(baseName, txt ? "txt" : "doc");
        String content = txt ? doc.toText() : doc.toHtml();
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        return new AiExportFile(fileName, txt ? CONTENT_TYPE_TXT : CONTENT_TYPE_DOC, bytes);
    }

    /**
     * 生成安全的下载文件名。
     */
    private String buildFileName(String baseName, String extension) {
        String cleaned = defaultIfBlank(baseName, "导出文件")
                .replaceAll("[\\\\/:*?\"<>|]", "-")
                .replaceAll("\\s+", " ")
                .trim();
        if (cleaned.length() > MAX_FILE_NAME_LENGTH) {
            cleaned = cleaned.substring(0, MAX_FILE_NAME_LENGTH);
        }
        return cleaned + "." + extension;
    }

    /**
     * 课堂流程格式化为「环节（分钟）：说明」。
     */
    private List<String> numberedProcess(List<AiLessonProcessVO> process) {
        List<String> lines = new ArrayList<>();
        if (process == null) {
            return lines;
        }
        for (AiLessonProcessVO item : process) {
            if (item == null) {
                continue;
            }
            String minutes = item.getMinutes() == null ? "-" : String.valueOf(item.getMinutes());
            lines.add(defaultIfBlank(item.getStage(), "环节") + "（" + minutes + "分钟）："
                    + defaultIfBlank(item.getDetail(), "-"));
        }
        return lines;
    }

    /**
     * 列表加序号。
     */
    private List<String> numbered(List<String> items) {
        List<String> lines = new ArrayList<>();
        if (items == null) {
            return lines;
        }
        for (String item : items) {
            String value = trim(item);
            if (StringUtils.hasText(value)) {
                lines.add((lines.size() + 1) + ". " + value);
            }
        }
        return lines;
    }

    /**
     * 用指定分隔符连接非空片段。
     */
    private String join(String... parts) {
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            String value = trim(part);
            if (!StringUtils.hasText(value)) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(" · ");
            }
            builder.append(value);
        }
        return builder.toString();
    }

    private String value(Integer number) {
        return number == null ? "0" : String.valueOf(number);
    }

    private String defaultIfBlank(String value, String fallback) {
        return StringUtils.hasText(value) ? trim(value) : fallback;
    }

    private String trim(String value) {
        return AiEduUtils.trim(value);
    }

    /**
     * 导出文档模型：标题 + 元信息 + 提示 + 分节内容。
     */
    private static final class Doc {
        private final String title;
        private final List<String> meta = new ArrayList<>();
        private final List<String> notes = new ArrayList<>();
        private final List<Section> sections = new ArrayList<>();

        private Doc(String title) {
            this.title = title;
        }

        private void addMeta(String value) {
            if (StringUtils.hasText(value)) {
                meta.add(value);
            }
        }

        private void addNote(String value) {
            if (StringUtils.hasText(value)) {
                notes.add(value);
            }
        }

        private void addSection(String title, List<String> lines) {
            sections.add(new Section(title, lines));
        }

        private String toText() {
            StringBuilder builder = new StringBuilder(title).append('\n');
            for (String item : meta) {
                builder.append(item).append('\n');
            }
            builder.append('\n');
            for (String note : notes) {
                builder.append("【提示】").append(note).append('\n');
            }
            if (!notes.isEmpty()) {
                builder.append('\n');
            }
            for (Section section : sections) {
                builder.append(section.title).append('\n');
                for (String line : section.lines) {
                    builder.append(line).append('\n');
                }
                builder.append('\n');
            }
            return builder.toString();
        }

        private String toHtml() {
            StringBuilder builder = new StringBuilder(512);
            builder.append("<!DOCTYPE html><html><head><meta charset=\"utf-8\"><title>")
                    .append(escape(title)).append("</title>")
                    .append("<style>body{font-family:\"Microsoft YaHei\",\"PingFang SC\",sans-serif;line-height:1.8;")
                    .append("color:#222;}h1{font-size:20pt;margin:0 0 6pt;}h2{font-size:14pt;margin:18pt 0 6pt;}")
                    .append(".meta{color:#555;font-size:10.5pt;}.note{color:#b26a00;font-size:10.5pt;}")
                    .append("p{margin:2pt 0;}</style></head><body>")
                    .append("<h1>").append(escape(title)).append("</h1>");
            for (String item : meta) {
                builder.append("<p class=\"meta\">").append(escape(item)).append("</p>");
            }
            for (String note : notes) {
                builder.append("<p class=\"note\">提示：").append(escape(note)).append("</p>");
            }
            for (Section section : sections) {
                builder.append("<h2>").append(escape(section.title)).append("</h2>");
                for (String line : section.lines) {
                    builder.append("<p>").append(escape(line)).append("</p>");
                }
            }
            return builder.append("</body></html>").toString();
        }

        private String escape(String value) {
            if (value == null) {
                return "";
            }
            return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;");
        }
    }

    /**
     * 文档分节。
     */
    private static final class Section {
        private final String title;
        private final List<String> lines;

        private Section(String title, List<String> lines) {
            this.title = title;
            this.lines = lines == null ? new ArrayList<>() : lines;
        }
    }
}
