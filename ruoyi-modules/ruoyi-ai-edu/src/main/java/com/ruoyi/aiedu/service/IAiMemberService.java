package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.vo.AiMemberOverviewVO;

/**
 * AI会员中心服务。
 *
 * @author ruoyi
 */
public interface IAiMemberService {
    AiMemberOverviewVO overview(Long userId);
}
