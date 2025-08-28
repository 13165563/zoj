package com.yupi.zoj.judge;

import com.yupi.zoj.judge.strategy.DefaultJudgeStrategy;
import com.yupi.zoj.judge.strategy.JavaLanguageJudgeStrategy;
import com.yupi.zoj.judge.strategy.JudgeStrategy;
import com.yupi.zoj.model.entity.QuestionSubmit;
import org.springframework.stereotype.Component;

/**
 * 判题管理器
 * 根据不同条件选择合适的判题策略
 */
@Component
public class JudgeManager {
    
    /**
     * 根据题目提交信息选择合适的判题策略
     *
     * @param questionSubmit 题目提交信息
     * @return 判题策略
     */
    public JudgeStrategy getJudgeStrategy(QuestionSubmit questionSubmit) {
        String language = questionSubmit.getLanguage();
        
        // 根据编程语言选择不同的判题策略
        switch (language) {
            case "java":
                // Java语言使用专门的判题策略
                return new JavaLanguageJudgeStrategy();
            default:
                // 其他语言使用默认判题策略
                return new DefaultJudgeStrategy();
        }
    }
}
