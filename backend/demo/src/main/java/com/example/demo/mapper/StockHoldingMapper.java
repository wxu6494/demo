package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.dto.ShareholderDTO;
import com.example.demo.dto.ShareholderPortfolioDTO;
import com.example.demo.entity.StockHolding;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface StockHoldingMapper extends BaseMapper<StockHolding> {

    /**
     * 查询某公司的所有股东（联表查询）
     */
    @Select("SELECT s.id as shareholderId, s.name as shareholderName, h.share_count as shareCount " +
            "FROM stock_holding h " +
            "LEFT JOIN shareholder s ON h.shareholder_id = s.id " +
            "WHERE h.company_code = #{code}")
    List<ShareholderDTO> getShareholdersByCompany(@Param("code") String code);

    /**
     * 查询某股东的持仓组合（联表查询）
     */
    @Select("SELECT c.code as companyCode, c.name as companyName, h.share_count as shareCount " +
            "FROM stock_holding h " +
            "LEFT JOIN company c ON h.company_code = c.code " +
            "WHERE h.shareholder_id = #{shareholderId}")
    List<ShareholderPortfolioDTO> getPortfolioByShareholder(@Param("shareholderId") Long shareholderId);

    /**
     * 根据股东ID删除所有持股记录
     */
    @Delete("DELETE FROM stock_holding WHERE shareholder_id = #{shareholderId}")
    int deleteByShareholder(@Param("shareholderId") Long shareholderId);

    /**
     * 根据公司代码删除所有持股记录
     */
    @Delete("DELETE FROM stock_holding WHERE company_code = #{companyCode}")
    int deleteByCompany(@Param("companyCode") String companyCode);

    /**
     * 查询股东持有的所有公司代码（用于清理缓存）
     */
    @Select("SELECT company_code FROM stock_holding WHERE shareholder_id = #{shareholderId}")
    List<String> getCompanyCodesByShareholder(@Param("shareholderId") Long shareholderId);

    /**
     * 查询公司的所有股东ID（用于清理缓存）
     */
    @Select("SELECT shareholder_id FROM stock_holding WHERE company_code = #{companyCode}")
    List<Long> getShareholderIdsByCompany(@Param("companyCode") String companyCode);
}
