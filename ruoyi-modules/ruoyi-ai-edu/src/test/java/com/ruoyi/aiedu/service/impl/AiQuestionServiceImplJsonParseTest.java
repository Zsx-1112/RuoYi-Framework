package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.aiedu.domain.vo.AiQuestionItemVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * AI 出题返回值解析单元测试。
 *
 * <p>回归的真实故障：国产模型在中文 analysis 里直接输出 ASCII 直引号引用词语
 * （如 {@code 用"粉红""浅粉"等}），未转义，导致 JSON 字符串被提前截断，
 * 解析在下一个中文字符处报 “was expecting comma to separate Object entries”。
 * RAW_WITH_CJK_QUOTES 为线上真实返回样本，作为黄金用例。
 */
class AiQuestionServiceImplJsonParseTest {

    /** 真实故障样本：4 道题，覆盖内容引号的全部出现形态。 */
    private static final String RAW_WITH_CJK_QUOTES =
            "[{\"type\":\"看图题\",\"difficulty\":2,\"content\":\"看图，荷花的花瓣是什么颜色的？\",\"options\":[],"
                    + "\"answer\":\"粉红色\",\"analysis\":\"教师可指着图片引导幼儿观察花瓣颜色，鼓励用\"粉红\"\"浅粉\"等具体词语描述。\"},"
                    + "{\"type\":\"看图题\",\"difficulty\":2,\"content\":\"看图，微风吹过时，荷花在做什么？\",\"options\":[],"
                    + "\"answer\":\"轻轻摇曳\",\"analysis\":\"教师可模仿风吹动作，引导幼儿感受荷花摇摆的样子，用\"轻轻\"\"摇\"等词表达。\"},"
                    + "{\"type\":\"看图题\",\"difficulty\":2,\"content\":\"看图，荷叶是什么形状的？\",\"options\":[],"
                    + "\"answer\":\"圆圆的，像大圆盘\",\"analysis\":\"教师可让幼儿用手比划圆形，观察荷叶形状，用\"圆圆的\"\"大大的\"等词描述。\"},"
                    + "{\"type\":\"看图题\",\"difficulty\":2,\"content\":\"看图，你觉得荷花像什么？\",\"options\":[],"
                    + "\"answer\":\"像穿着粉裙的小姑娘\",\"analysis\":\"教师可引导幼儿用具体词语表达感受，鼓励说出\"我觉得…因为…\"。\"}]";

    private AiQuestionServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AiQuestionServiceImpl();
        ReflectionTestUtils.setField(service, "objectMapper", new ObjectMapper());
    }

    @SuppressWarnings("unchecked")
    private List<AiQuestionItemVO> parse(String text) {
        return (List<AiQuestionItemVO>) ReflectionTestUtils.invokeMethod(service, "parseAiQuestionList", text);
    }

    private String normalize(String text) {
        return ReflectionTestUtils.invokeMethod(service, "normalizeCjkQuotes", text);
    }

    private List<String> scan(String text) {
        return ReflectionTestUtils.invokeMethod(service, "scanJsonCandidates", text);
    }

    @Test
    @DisplayName("真实故障样本：中文正文里的直引号不再导致解析失败")
    void realFailureSampleIsParsed() {
        List<AiQuestionItemVO> questions = parse(RAW_WITH_CJK_QUOTES);
        assertThat(questions).hasSize(4);
        assertThat(questions.get(0).getContent()).isEqualTo("看图，荷花的花瓣是什么颜色的？");
        assertThat(questions.get(0).getAnswer()).isEqualTo("粉红色");
    }

    @Test
    @DisplayName("内容引号被替换为中文引号，且按开闭配对")
    void contentQuotesBecomePairedCjkQuotes() {
        String normalized = normalize("鼓励用\"粉红\"\"浅粉\"等具体词语描述。");
        assertThat(normalized).isEqualTo("鼓励用“粉红”“浅粉”等具体词语描述。");
    }

    @Test
    @DisplayName("内容引号后紧跟中文标点时也能正确闭合")
    void contentQuoteFollowedByCjkPunctuationIsClosed() {
        String normalized = normalize("鼓励说出\"我觉得…因为…\"。");
        assertThat(normalized).isEqualTo("鼓励说出“我觉得…因为…”。");
    }

    @Test
    @DisplayName("合法闭合引号不被误改")
    void legitimateClosingQuotesAreUntouched() {
        String json = "{\"content\":\"真色\",\"answer\":\"粉红色\",\"analysis\":\"粉红色很美。\"}";
        assertThat(normalize(json)).isEqualTo(json);
    }

    @Test
    @DisplayName("字符串字面量内的右花括号与右方括号不影响配对扫描")
    void bracketsInsideStringLiteralsAreIgnored() {
        String json = "[{\"content\":\"收尾符号是 } 和 ]\"},{\"content\":\"第二题\"}]";
        List<String> candidates = scan(json);
        assertThat(candidates).hasSize(1);
        assertThat(parse(json)).hasSize(2);
    }

    @Test
    @DisplayName("markdown 代码块包裹仍可解析")
    void markdownFencedJsonIsParsed() {
        List<AiQuestionItemVO> questions = parse("```json\n[{\"content\":\"题干\",\"answer\":\"A\"}]\n```");
        assertThat(questions).hasSize(1);
        assertThat(questions.get(0).getContent()).isEqualTo("题干");
    }

    @Test
    @DisplayName("模型输出多个 JSON 块时取可解析的那个")
    void multipleJsonBlocksYieldMultipleCandidates() {
        List<String> candidates = scan("[{\"content\":\"第一批\"}]\n说明文字\n[{\"content\":\"第二批\"}]");
        assertThat(candidates).hasSize(2);
        List<AiQuestionItemVO> questions = parse("[{\"content\":\"第一批\"}]\n[{\"content\":\"第二批\"}]");
        assertThat(questions).hasSize(1);
        assertThat(questions.get(0).getContent()).isEqualTo("第一批");
    }

    @Test
    @DisplayName("字符串内未转义的换行通过控制符兜底修复")
    void unescapedNewlineInStringIsRecovered() {
        List<AiQuestionItemVO> questions = parse("[{\"content\":\"第一行\n第二行\",\"answer\":\"A\"}]");
        assertThat(questions).hasSize(1);
        assertThat(questions.get(0).getContent()).isEqualTo("第一行\n第二行");
    }

    @Test
    @DisplayName("纯文本或空输入返回空列表而非抛异常")
    void nonJsonInputReturnsEmptyList() {
        assertThat(parse("")).isEmpty();
        assertThat(parse("   ")).isEmpty();
        assertThat(parse("抱歉，我无法完成该请求。")).isEmpty();
    }
}