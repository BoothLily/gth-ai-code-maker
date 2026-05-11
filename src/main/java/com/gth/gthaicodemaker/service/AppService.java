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
