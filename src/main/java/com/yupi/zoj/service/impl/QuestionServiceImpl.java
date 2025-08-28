package com.yupi.zoj.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yupi.zoj.common.ErrorCode;
import com.yupi.zoj.exception.BusinessException;
import com.yupi.zoj.exception.ThrowUtils;
import com.yupi.zoj.mapper.QuestionMapper;
import com.yupi.zoj.model.dto.question.QuestionJudgeCase;
import com.yupi.zoj.model.dto.question.QuestionJudgeConfig;
import com.yupi.zoj.model.dto.question.QuestionQueryRequest;
import com.yupi.zoj.model.entity.Question;
import com.yupi.zoj.model.entity.User;
import com.yupi.zoj.model.vo.QuestionVO;
import com.yupi.zoj.model.vo.UserVO;
import com.yupi.zoj.service.QuestionService;
import com.yupi.zoj.service.UserService;
import com.yupi.zoj.utils.SqlUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 题目服务实现类
 */
@Service
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {

    @Resource
    private UserService userService;

    /**
     * 校验题目是否合法
     *
     * @param question 题目信息
     * @param add      是否为创建操作
     */
    @Override
    public void validQuestion(Question question, boolean add) {
        if (question == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        String title = question.getTitle();
        String content = question.getContent();
        String tags = question.getTags();
        String judgeCase = question.getJudgeCase();
        String judgeConfig = question.getJudgeConfig();

        // 创建时，参数不能为空
        if (add) {
            ThrowUtils.throwIf(StringUtils.isAnyBlank(title, content, tags, judgeCase, judgeConfig), ErrorCode.PARAMS_ERROR);
        }

        // 参数校验
        if (StringUtils.isNotBlank(title) && title.length() > 80) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "标题过长");
        }

        if (StringUtils.isNotBlank(content) && content.length() > 8192) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "内容过长");
        }

        if (StringUtils.isNotBlank(tags) && tags.length() > 1024) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "标签过长");
        }

        // 判题用例校验
        if (StringUtils.isNotBlank(judgeCase)) {
            try {
                List<QuestionJudgeCase> judgeCaseList = JSONUtil.toList(judgeCase, QuestionJudgeCase.class);
                if (judgeCaseList.isEmpty()) {
                    throw new BusinessException(ErrorCode.PARAMS_ERROR, "判题用例不能为空");
                }
                for (QuestionJudgeCase each : judgeCaseList) {
                    // 允许input为空，但output不能为空
                    if (StringUtils.isBlank(each.getOutput())) {
                        throw new BusinessException(ErrorCode.PARAMS_ERROR, "判题用例的输出不能为空");
                    }

                    // input可以为空，但如果有内容则需要校验长度
                    if (StringUtils.isNotBlank(each.getInput()) && each.getInput().length() > 2048) {
                        throw new BusinessException(ErrorCode.PARAMS_ERROR, "判题用例的输入过长");
                    }

                    if (each.getOutput().length() > 2048) {
                        throw new BusinessException(ErrorCode.PARAMS_ERROR, "判题用例的输出过长");
                    }
                }
            } catch (Exception e) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "判题用例格式错误");
            }
        }


        // 判题配置校验
        if (StringUtils.isNotBlank(judgeConfig)) {
            try {
                QuestionJudgeConfig config = JSONUtil.toBean(judgeConfig, QuestionJudgeConfig.class);
                if (config.getTimeLimit() != null && (config.getTimeLimit() < 0 || config.getTimeLimit() > 100000)) {
                    throw new BusinessException(ErrorCode.PARAMS_ERROR, "时间限制应在0-100000ms之间");
                }

                if (config.getMemoryLimit() != null && (config.getMemoryLimit() < 0 || config.getMemoryLimit() > 1000000)) {
                    throw new BusinessException(ErrorCode.PARAMS_ERROR, "内存限制应在0-1000000KB之间");
                }

                if (config.getStackLimit() != null && (config.getStackLimit() < 0 || config.getStackLimit() > 1000000)) {
                    throw new BusinessException(ErrorCode.PARAMS_ERROR, "堆栈限制应在0-1000000KB之间");
                }
            } catch (Exception e) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "判题配置格式错误");
            }
        }
    }

    /**
     * 获取题目封装类
     */
    @Override
    public QuestionVO getQuestionVO(Question question, HttpServletRequest request) {
        QuestionVO questionVO = QuestionVO.objToVo(question);
        // 关联用户信息
        Long userId = question.getUserId();
        User user = null;
        if (userId != null && userId > 0) {
            user = userService.getById(userId);
        }
        UserVO userVO = userService.getUserVO(user);
        questionVO.setUserVO(userVO);
        return questionVO;
    }

    /**
     * 获取题目分页封装类
     */
    @Override
    public Page<QuestionVO> getQuestionVOPage(Page<Question> questionPage, HttpServletRequest request) {
        List<Question> questionList = questionPage.getRecords();
        Page<QuestionVO> questionVOPage = new Page<>(questionPage.getCurrent(), questionPage.getSize(), questionPage.getTotal());
        if (CollUtil.isEmpty(questionList)) {
            return questionVOPage;
        }

        // 关联用户信息
        Set<Long> userIdSet = questionList.stream().map(Question::getUserId).collect(Collectors.toSet());
        Map<Long, List<User>> userIdUserListMap = userService.listByIds(userIdSet).stream()
                .collect(Collectors.groupingBy(User::getId));

        // 填充信息
        List<QuestionVO> questionVOList = questionList.stream().map(question -> {
            QuestionVO questionVO = QuestionVO.objToVo(question);
            Long userId = question.getUserId();
            User user = null;
            if (userIdUserListMap.containsKey(userId)) {
                user = userIdUserListMap.get(userId).get(0);
            }
            questionVO.setUserVO(userService.getUserVO(user));
            return questionVO;
        }).collect(Collectors.toList());

        questionVOPage.setRecords(questionVOList);
        return questionVOPage;
    }

    /**
     * 获取查询条件
     */
    @Override
    public QueryWrapper<Question> getQueryWrapper(QuestionQueryRequest questionQueryRequest) {
        QueryWrapper<Question> queryWrapper = new QueryWrapper<>();
        if (questionQueryRequest == null) {
            return queryWrapper;
        }

        Long id = questionQueryRequest.getId();
        String title = questionQueryRequest.getTitle();
        String content = questionQueryRequest.getContent();
        List<String> tags = questionQueryRequest.getTags();
        String answer = questionQueryRequest.getAnswer();
        Long userId = questionQueryRequest.getUserId();
        String sortField = questionQueryRequest.getSortField();
        String sortOrder = questionQueryRequest.getSortOrder();

        // 精确查询
        queryWrapper.eq(ObjectUtils.isNotEmpty(id), "id", id);
        queryWrapper.eq(ObjectUtils.isNotEmpty(answer), "answer", answer);
        queryWrapper.eq(ObjectUtils.isNotEmpty(userId), "userId", userId);

        // 模糊查询
        queryWrapper.like(StringUtils.isNotBlank(title), "title", title);
        queryWrapper.like(StringUtils.isNotBlank(content), "content", content);
        queryWrapper.like(StringUtils.isNotBlank(answer), "answer", answer);

        // 标签查询（JSON格式）
        if (CollUtil.isNotEmpty(tags)) {
            for (String tag : tags) {
                queryWrapper.like("tags", "\"" + tag + "\"");
            }
        }

        // 排序
        queryWrapper.orderBy(SqlUtils.validSortField(sortField), sortOrder.equals("asc"), sortField);

        return queryWrapper;
    }
}
