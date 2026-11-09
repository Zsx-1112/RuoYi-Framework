package com.ruoyi.aiedu.es.repository;

import java.util.List;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import com.ruoyi.aiedu.es.domain.AiScheduleEs;

/**
 * 课程安排ES仓储接口
 *
 * @author ruoyi
 */
public interface AiScheduleEsRepository extends ElasticsearchRepository<AiScheduleEs, Long> {

    /**
     * 根据班级ID查询
     */
    List<AiScheduleEs> findByClassId(Long classId);

    /**
     * 根据教师ID查询
     */
    List<AiScheduleEs> findByTeacherUserId(Long teacherUserId);

    /**
     * 根据学期ID查询
     */
    List<AiScheduleEs> findBySemesterId(Long semesterId);

    /**
     * 根据科目查询
     */
    List<AiScheduleEs> findBySubject(String subject);

    /**
     * 根据状态查询
     */
    List<AiScheduleEs> findByStatus(String status);
}
