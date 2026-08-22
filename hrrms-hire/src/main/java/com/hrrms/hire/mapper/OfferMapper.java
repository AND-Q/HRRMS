package com.hrrms.hire.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrrms.hire.entity.Offer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 录用数据访问层
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Mapper
public interface OfferMapper extends BaseMapper<Offer> {

    @Select({
            "SELECT COUNT(*) > 0 FROM offer o",
            "INNER JOIN interview i ON o.offer_id = i.id",
            "INNER JOIN resume r ON i.resume_id = r.id",
            "WHERE o.id = #{offerId} AND r.candidate_id = #{candidateId}"
    })
    boolean belongsToCandidate(@Param("offerId") Long offerId, @Param("candidateId") Long candidateId);
}
