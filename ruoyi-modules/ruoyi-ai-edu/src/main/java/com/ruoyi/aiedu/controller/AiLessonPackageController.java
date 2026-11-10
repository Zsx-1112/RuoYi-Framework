package com.ruoyi.aiedu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.aiedu.service.IAiLessonPackageService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;

/**
 * 用户端课时包接口。
 *
 * <p>只暴露已上架的课时包；下单复用 {@code POST /order/create}，
 * 通过 {@code itemType=LESSON_PACKAGE} 区分商品类型。</p>
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/lesson/package")
public class AiLessonPackageController extends BaseController {

    @Autowired
    private IAiLessonPackageService lessonPackageService;

    @GetMapping("/list")
    public AjaxResult list() {
        return success(lessonPackageService.listEnabled());
    }
}
