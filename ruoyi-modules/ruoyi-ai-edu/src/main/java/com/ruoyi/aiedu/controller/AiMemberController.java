package com.ruoyi.aiedu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.aiedu.service.IAiMemberService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.utils.SecurityUtils;

/**
 * AI会员中心接口。
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/member")
public class AiMemberController extends BaseController {
    @Autowired
    private IAiMemberService memberService;

    @GetMapping("/overview")
    public AjaxResult overview() {
        return success(memberService.overview(SecurityUtils.getUserId()));
    }
}
