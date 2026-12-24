package interview.repository;

import interview.model.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    
    /**
     * 根据用户ID查找简历投递记录
     * 
     * @param userId 用户ID
     * @return 简历投递记录列表
     */
    List<JobApplication> findByUserId(Long userId);
    
    /**
     * 根据用户ID和岗位ID查找简历投递记录
     * 
     * @param userId 用户ID
     * @param jobId 岗位ID
     * @return 简历投递记录列表
     */
    List<JobApplication> findByUserIdAndJobId(Long userId, Integer jobId);
    
    /**
     * 根据岗位ID查找简历投递记录
     * 
     * @param jobId 岗位ID
     * @return 简历投递记录列表
     */
    List<JobApplication> findByJobId(Integer jobId);
    
    /**
     * 根据状态查找简历投递记录
     * 
     * @param status 状态
     * @return 简历投递记录列表
     */
    List<JobApplication> findByStatus(Integer status);

    /**
     * 根据简历ID查找投递记录，用于判断简历是否被占用
     */
    List<JobApplication> findByResumeId(Long resumeId);

    /**
     * 公司内在时间窗的总投递数量 - 使用job_applications表统计所有投递
     */
    @Query(value = "SELECT COUNT(*) FROM job_applications ja " +
            "JOIN job j ON j.id = ja.job_id " +
            "WHERE j.company_id = :companyId AND ja.create_time BETWEEN :start AND :end", 
            nativeQuery = true)
    long countByCompanyAndCreateTimeBetween(@Param("companyId") Long companyId,
                                            @Param("start") LocalDateTime start,
                                            @Param("end") LocalDateTime end);

    /**
     * 时间序列：按月统计公司投递量 - 使用job_applications表
     */
    @Query(value = "SELECT DATE_FORMAT(ja.create_time, '%Y-%m') AS ym, COUNT(*) AS cnt " +
            "FROM job_applications ja JOIN job j ON j.id = ja.job_id " +
            "WHERE j.company_id = :companyId AND ja.create_time BETWEEN :start AND :end " +
            "GROUP BY ym ORDER BY ym", nativeQuery = true)
    List<Object[]> timeSeriesByMonth(@Param("companyId") Long companyId,
                                     @Param("start") LocalDateTime start,
                                     @Param("end") LocalDateTime end);

    /**
     * 统计 period 内各 categoryType 的投递数量，取 TopN - 使用job_applications表
     */
    @Query(value = "SELECT j.categoryType AS categoryType, COUNT(*) AS c " +
            "FROM job_applications ja JOIN job j ON j.id = ja.job_id " +
            "WHERE j.company_id = :companyId AND ja.create_time BETWEEN :start AND :end " +
            "GROUP BY j.categoryType ORDER BY c DESC LIMIT :limit", nativeQuery = true)
    List<Object[]> topCategoryTypes(@Param("companyId") Long companyId,
                                    @Param("start") LocalDateTime start,
                                    @Param("end") LocalDateTime end,
                                    @Param("limit") int limit);

    /**
     * period 内按月、指定类别集合的投递量 - 使用job_applications表
     */
    @Query(value = "SELECT DATE_FORMAT(ja.create_time, '%Y-%m') AS ym, j.categoryType, COUNT(*) AS cnt " +
            "FROM job_applications ja JOIN job j ON j.id = ja.job_id " +
            "WHERE j.company_id = :companyId AND ja.create_time BETWEEN :start AND :end " +
            "AND j.categoryType IN (:categoryTypes) " +
            "GROUP BY ym, j.categoryType ORDER BY ym, j.categoryType", nativeQuery = true)
    List<Object[]> timeSeriesByMonthForCategories(@Param("companyId") Long companyId,
                                                  @Param("start") LocalDateTime start,
                                                  @Param("end") LocalDateTime end,
                                                  @Param("categoryTypes") List<String> categoryTypes);

    /**
     * 热门岗位 TopN - 使用job_applications表
     */
    @Query(value = "SELECT j.id, j.title, COUNT(*) AS applicationCount " +
            "FROM job_applications ja JOIN job j ON j.id = ja.job_id " +
            "WHERE j.company_id = :companyId AND ja.create_time BETWEEN :start AND :end " +
            "GROUP BY j.id, j.title ORDER BY applicationCount DESC LIMIT :limit", nativeQuery = true)
    List<Object[]> topJobs(@Param("companyId") Long companyId,
                           @Param("start") LocalDateTime start,
                           @Param("end") LocalDateTime end,
                           @Param("limit") int limit);

    /**
     * 在时间窗内已通过AI筛选通知数量 - 使用job_applications表
     */
    @Query(value = "SELECT COUNT(*) FROM job_applications ja JOIN job j ON j.id = ja.job_id " +
            "WHERE j.company_id = :companyId AND ja.ai_screening_notified_at IS NOT NULL " +
            "AND ja.ai_screening_notified_at BETWEEN :start AND :end",
            nativeQuery = true)
    long countNotifiedBetween(@Param("companyId") Long companyId,
                              @Param("start") LocalDateTime start,
                              @Param("end") LocalDateTime end);

    /**
     * 漏斗分析 - 统计各阶段数据 - 使用job_applications表
     * 状态说明: 1-待审核, 3-已安排面试, 4-面试已完成
     */
    @Query(value = "SELECT " +
            "COUNT(ja.id) AS applied, " +
            "SUM(CASE WHEN ja.status = 3 THEN 1 ELSE 0 END) AS scheduled, " +
            "SUM(CASE WHEN ja.status = 4 THEN 1 ELSE 0 END) AS completed, " +
            "SUM(CASE WHEN ja.ai_screening_notified_at IS NOT NULL THEN 1 ELSE 0 END) AS notified " +
            "FROM job_applications ja " +
            "JOIN job j ON j.id = ja.job_id " +
            "WHERE j.company_id = :companyId AND ja.create_time BETWEEN :start AND :end",
            nativeQuery = true)
    Object[] getFunnelData(@Param("companyId") Long companyId,
                          @Param("start") LocalDateTime start,
                          @Param("end") LocalDateTime end);
} 