package jp.co.sfrontier.ss3.app.statistics.repository.mybatis;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import jp.co.sfrontier.ss3.app.statistics.dto.StatisticsCount;

/**
 * 対戦結果の検索SQLを実行するMapper
 */
@Mapper
public interface StatisticsMapper {

    /**
     * 指定されたユーザーの対戦成績をゲーム種別ごとに集計して取得する。
     *
     * @param userId ユーザーID
     * @return ゲーム種別ごとの対戦成績の集計結果
     */
	List<StatisticsCount> findStatisticsByUserId(@Param("userId") Long userId);


}
