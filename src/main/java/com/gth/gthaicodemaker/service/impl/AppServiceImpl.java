package com.gth.gthaicodemaker.service.impl;

import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.gth.gthaicodemaker.model.entity.App;
import com.gth.gthaicodemaker.mapper.AppMapper;
import com.gth.gthaicodemaker.service.AppService;
import org.springframework.stereotype.Service;

/**
 * 应用 服务层实现。
 *
 * @author gth
 */
@Service
public class AppServiceImpl extends ServiceImpl<AppMapper, App>  implements AppService{

}
