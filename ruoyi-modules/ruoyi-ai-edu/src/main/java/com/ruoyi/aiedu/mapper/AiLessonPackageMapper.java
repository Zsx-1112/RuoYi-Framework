package com.ruoyi.aiedu.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.aiedu.domain.AiLessonPackage;

/**
 * 课时包 Mapper。
 *
 * @author ruoyi
 */
public interface AiLessonPackageMapper {

    /**
     * 查询已上架课时包（用户端下单可选）。
     */
    List<AiLessonPackage> selectEnabledPackages();

    /**
     * 后台查询课时包列表。
     */
    List<AiLessonPackage> selectPackages(AiLessonPackage query);

    AiLessonPackage selectByPackageId(@Param("packageId") Long packageId);

    int insertPackage(AiLessonPackage lessonPackage);

    int updatePackage(AiLessonPackage lessonPackage);

    int deletePackage(@Param("packageId") Long packageId);
}
