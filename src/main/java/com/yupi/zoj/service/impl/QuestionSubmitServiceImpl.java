package com.yupi.zoj.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yupi.zoj.common.ErrorCode;
import com.yupi.zoj.exception.BusinessException;
import com.yupi.zoj.exception.ThrowUtils;
import com.yupi.zoj.judge.JudgeService;
import com.yupi.zoj.judge.codesandbox.model.JudgeInfo;
import com.yupi.zoj.mapper.QuestionSubmitMapper;
import com.yupi.zoj.model.dto.questionsubmit.QuestionSubmitAddRequest;
import com.yupi.zoj.model.dto.questionsubmit.QuestionSubmitQueryRequest;
import com.yupi.zoj.model.entity.Question;
import com.yupi.zoj.model.entity.QuestionSubmit;
import com.yupi.zoj.model.entity.User;
import com.yupi.zoj.model.enums.QuestionSubmitStatusEnum;
import com.yupi.zoj.model.vo.QuestionSubmitVO;
import com.yupi.zoj.model.vo.QuestionVO;
import com.yupi.zoj.service.QuestionService;
import com.yupi.zoj.service.QuestionSubmitService;
import com.yupi.zoj.service.UserService;
import com.yupi.zoj.utils.SqlUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author zluolan
 * @description 针对表【question_submit(题目提交)】的数据库操作Service实现
 * @createDate 2025-08-03 21:13:59
 */
@Service
public class QuestionSubmitServiceImpl extends ServiceImpl<QuestionSubmitMapper, QuestionSubmit>
        implements QuestionSubmitService {
    
    private static final Logger log = LoggerFactory.getLogger(QuestionSubmitServiceImpl.class);

    @Resource
    private QuestionService questionService;

    @Resource
    private UserService userService;
    
    @Resource
    private JudgeService judgeService;
    

    /**
     * 提交题目
     *
     * @param questionSubmitAddRequest
     * @param loginUser
     * @return
     */
    @Override
    public long doQuestionSubmit(QuestionSubmitAddRequest questionSubmitAddRequest, User loginUser) {
        // 校验参数
        if (questionSubmitAddRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        Long questionId = questionSubmitAddRequest.getQuestionId();
        String language = questionSubmitAddRequest.getLanguage();
        String code = questionSubmitAddRequest.getCode();

        // 参数校验
        ThrowUtils.throwIf(questionId == null || questionId <= 0, ErrorCode.PARAMS_ERROR, "题目ID不合法");
        ThrowUtils.throwIf(StringUtils.isBlank(language), ErrorCode.PARAMS_ERROR, "编程语言不能为空");
        ThrowUtils.throwIf(StringUtils.isBlank(code), ErrorCode.PARAMS_ERROR, "提交代码不能为空");
        ThrowUtils.throwIf(code.length() > 100000, ErrorCode.PARAMS_ERROR, "代码长度过长");

        // 校验编程语言是否支持
        if (!questionSubmitAddRequest.isValidLanguage()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "不支持的编程语言");
        }

        // 判断题目是否存在
        Question question = questionService.getById(questionId);
        ThrowUtils.throwIf(question == null, ErrorCode.NOT_FOUND_ERROR, "题目不存在");

        // 保存提交记录
        QuestionSubmit questionSubmit = new QuestionSubmit();
        questionSubmit.setQuestionId(questionId);
        questionSubmit.setUserId(loginUser.getId());
        questionSubmit.setLanguage(language);
        questionSubmit.setCode(code);
        // 使用枚举设置初始状态
        questionSubmit.setStatus(QuestionSubmitStatusEnum.WAITING.getValue());

        boolean saveResult = this.save(questionSubmit);
        ThrowUtils.throwIf(!saveResult, ErrorCode.OPERATION_ERROR, "提交失败");

        // 增加题目的提交数
        questionService.lambdaUpdate()
                .eq(Question::getId, questionId)
                .setSql("submitNum = submitNum + 1")
                .update();
                
        // 异步执行判题服务
        // 为了打破循环依赖，我们传递QuestionSubmit和Question对象而不是ID
        new Thread(() -> {
            try {
                judgeService.doJudge(questionSubmit, question);
            } catch (Exception e) {
                log.error("判题服务执行失败", e);
            }
        }).start();

        return questionSubmit.getId();
    }

    /**
     * 获取查询包装类
     *
     * @param questionSubmitQueryRequest
     * @return
     */
    @Override
    public QueryWrapper<QuestionSubmit> getQueryWrapper(QuestionSubmitQueryRequest questionSubmitQueryRequest) {
        QueryWrapper<QuestionSubmit> queryWrapper = new QueryWrapper<>();
        if (questionSubmitQueryRequest == null) {
            return queryWrapper;
        }

        Long questionId = questionSubmitQueryRequest.getQuestionId();
        Long userId = questionSubmitQueryRequest.getUserId();
        String language = questionSubmitQueryRequest.getLanguage();
        Integer status = questionSubmitQueryRequest.getStatus();
        String sortField = questionSubmitQueryRequest.getSortField();
        String sortOrder = questionSubmitQueryRequest.getSortOrder();

        // 精确查询
        queryWrapper.eq(ObjectUtils.isNotEmpty(questionId), "questionId", questionId);
        queryWrapper.eq(ObjectUtils.isNotEmpty(userId), "userId", userId);
        queryWrapper.eq(ObjectUtils.isNotEmpty(status), "status", status);

        // 模糊查询
        queryWrapper.like(StringUtils.isNotBlank(language), "language", language);

        // 排序
        queryWrapper.orderBy(SqlUtils.validSortField(sortField),
                sortOrder.equals("asc"), sortField);

        return queryWrapper;
    }

    /**
     * 获取题目提交封装
     *
     * @param questionSubmit
     * @param loginUser
     * @return
     */
    @Override
    public QuestionSubmitVO getQuestionSubmitVO(QuestionSubmit questionSubmit, User loginUser) {
        QuestionSubmitVO questionSubmitVO = new QuestionSubmitVO();
        BeanUtils.copyProperties(questionSubmit, questionSubmitVO);

        // 仅管理员或本人可见代码
        if (userService.isAdmin(loginUser) || loginUser.getId().equals(questionSubmit.getUserId())) {
            questionSubmitVO.setCode(questionSubmit.getCode());
        }

        // 关联用户信息
        Long userId = questionSubmit.getUserId();
        User user = userService.getById(userId);
        questionSubmitVO.setUserVO(userService.getUserVO(user));

        // 关联题目信息
        Long questionId = questionSubmit.getQuestionId();
        Question question = questionService.getById(questionId);
        questionSubmitVO.setQuestionVO(QuestionVO.objToVo(question));

        return questionSubmitVO;
    }

    /**
     * 获取题目提交分页封装
     *
     * @param questionSubmitPage
     * @param loginUser
     * @return
     */
    @Override
    public Page<QuestionSubmitVO> getQuestionSubmitVOPage(Page<QuestionSubmit> questionSubmitPage, User loginUser) {
        List<QuestionSubmit> questionSubmitList = questionSubmitPage.getRecords();
        Page<QuestionSubmitVO> questionSubmitVOPage = new Page<>(questionSubmitPage.getCurrent(),
                questionSubmitPage.getSize(), questionSubmitPage.getTotal());

        if (cn.hutool.core.collection.CollUtil.isEmpty(questionSubmitList)) {
            return questionSubmitVOPage;
        }

        // 关联查询用户信息和题目信息
        Set<Long> userIdSet = questionSubmitList.stream().map(QuestionSubmit::getUserId).collect(Collectors.toSet());
        Set<Long> questionIdSet = questionSubmitList.stream().map(QuestionSubmit::getQuestionId).collect(Collectors.toSet());

        Map<Long, List<User>> userIdUserListMap = userService.listByIds(userIdSet).stream()
                .collect(Collectors.groupingBy(User::getId));

        Map<Long, List<Question>> questionIdQuestionListMap = questionService.listByIds(questionIdSet).stream()
                .collect(Collectors.groupingBy(Question::getId));

        // 填充信息
        List<QuestionSubmitVO> questionSubmitVOList = questionSubmitList.stream().map(questionSubmit -> {
            QuestionSubmitVO questionSubmitVO = new QuestionSubmitVO();
            BeanUtils.copyProperties(questionSubmit, questionSubmitVO);
            
            // 设置judgeInfo
            String judgeInfoStr = questionSubmit.getJudgeInfo();
            if (StringUtils.isNotBlank(judgeInfoStr)) {
                questionSubmitVO.setJudgeInfo(JSONUtil.toBean(judgeInfoStr, JudgeInfo.class));
            }

            // 关联用户信息
            Long userId = questionSubmit.getUserId();
            User user = null;
            if (userIdUserListMap.containsKey(userId)) {
                user = userIdUserListMap.get(userId).get(0);
            }
            questionSubmitVO.setUserVO(userService.getUserVO(user));

            // 关联题目信息
            Long questionId = questionSubmit.getQuestionId();
            Question question = null;
            if (questionIdQuestionListMap.containsKey(questionId)) {
                question = questionIdQuestionListMap.get(questionId).get(0);
            }
            questionSubmitVO.setQuestionVO(QuestionVO.objToVo(question));

            return questionSubmitVO;
        }).collect(Collectors.toList());

        questionSubmitVOPage.setRecords(questionSubmitVOList);
        return questionSubmitVOPage;
    }
}