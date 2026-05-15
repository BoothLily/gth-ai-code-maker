package com.gth.gthaicodemaker.service;

import com.gth.gthaicodemaker.model.dto.app.AppAddRequest;
import com.gth.gthaicodemaker.model.dto.app.AppQueryRequest;
import com.gth.gthaicodemaker.model.entity.User;
import com.gth.gthaicodemaker.model.vo.app.AppVO;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;
import com.gth.gthaicodemaker.model.entity.App;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 应用 服务层。
 *
 * @author gth
 */
public interface AppService extends IService<App> {

    /**
     * 创建应用
     *
     * @param appAddRequest 应用创建请求
     * @param loginUser 登录用户
     * @return 应用 ID
     */
    Long createApp(AppAddRequest appAddRequest, User loginUser);

    /**
     * 部署应用
     *
     * @param appId 应用 ID
     * @param loginUser 登录用户
     * @return 部署的 URL
     */
    String deployApp(Long appId, User loginUser);

    /**
     * 异步生成应用截图并更新封面
     *
     * @param appId  应用ID
     * @param appUrl 应用访问URL
     */
    void generateAppScreenshotAsync(Long appId, String appUrl);

    /**
     * 聊天生成代码
     *
     * @param appId 应用 ID
     * @param message 用户消息
     * @param loginUser 登录用户
     * @return 生成的代码
     */
    Flux<String> chatToGenCode(Long appId, String message, User loginUser);

    /**
     * 获取应用 VO 列表。
     *
     * @param appList
     * @return
     */
    List<AppVO> getAppVOList(List<App> appList);

    /**
     * 获取查询条件。
     *
     * @param appQueryRequest
     * @return
     */
    QueryWrapper getQueryWrapper(AppQueryRequest appQueryRequest);

    /**
     * 获取应用 VO。
     *
     * @param app
     * @return
     */
    AppVO getAppVO(App app);
}
