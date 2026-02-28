package com.spionsvet.service;

import com.google.cloud.translate.Translate;
import com.google.cloud.translate.TranslateOptions;
import com.google.cloud.translate.Translation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 翻译服务
 * <p>
 * 使用 Google Translate API 将斯洛伐克语翻译为中文
 * 实现缓存以提高性能并减少 API 调用
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Service
public class TranslationService {

    private static final Logger logger = LoggerFactory.getLogger(TranslationService.class);
    private static final String SOURCE_LANGUAGE = "sk";
    private static final String TARGET_LANGUAGE = "zh";

    @Value("${translation.api-key:}")
    private String apiKey;

    @Value("${translation.enabled:true}")
    private boolean translationEnabled;

    private Translate getTranslate() {
        if (apiKey == null || apiKey.isEmpty()) {
            logger.warn("未配置 Google Translate API 密钥，使用默认配置");
            return TranslateOptions.getDefaultInstance().getService();
        }
        return TranslateOptions.newBuilder()
                .setApiKey(apiKey)
                .build()
                .getService();
    }

    /**
     * 翻译单个文本
     *
     * @param text 待翻译的文本
     * @return 翻译后的文本
     */
    @Cacheable(value = "translations", key = "#text")
    public String translate(String text) {
        if (!translationEnabled) {
            return text;
        }

        if (text == null || text.trim().isEmpty()) {
            return text;
        }

        try {
            Translate translate = getTranslate();
            Translation translation = translate.translate(
                    text,
                    Translate.TranslateOption.sourceLanguage(SOURCE_LANGUAGE),
                    Translate.TranslateOption.targetLanguage(TARGET_LANGUAGE)
            );
            String translatedText = translation.getTranslatedText();
            logger.debug("翻译: {} -> {}", text, translatedText);
            return translatedText;
        } catch (Exception e) {
            logger.warn("翻译失败: {}, 返回原文", text, e);
            return text;
        }
    }

    /**
     * 批量翻译文本列表
     *
     * @param texts 待翻译的文本列表
     * @return 翻译后的文本列表
     */
    public List<String> translateBatch(List<String> texts) {
        if (texts == null || texts.isEmpty()) {
            return texts;
        }

        List<String> translatedTexts = new ArrayList<>();
        for (String text : texts) {
            translatedTexts.add(translate(text));
        }
        return translatedTexts;
    }

    /**
     * 翻译产品名称
     *
     * @param nameSk 斯洛伐克语产品名称
     * @return 中文产品名称
     */
    @Cacheable(value = "productNames", key = "#nameSk")
    public String translateProductName(String nameSk) {
        return translate(nameSk);
    }

    /**
     * 翻译分类名称
     *
     * @param categorySk 斯洛伐克语分类名称
     * @return 中文分类名称
     */
    @Cacheable(value = "categoryNames", key = "#categorySk")
    public String translateCategoryName(String categorySk) {
        return translate(categorySk);
    }

    /**
     * 翻译属性名称
     *
     * @param attributeSk 斯洛伐克语属性名称
     * @return 中文属性名称
     */
    @Cacheable(value = "attributeNames", key = "#attributeSk")
    public String translateAttributeName(String attributeSk) {
        return translate(attributeSk);
    }

    /**
     * 检查翻译服务是否可用
     *
     * @return 是否可用
     */
    public boolean isAvailable() {
        return translationEnabled;
    }
}
