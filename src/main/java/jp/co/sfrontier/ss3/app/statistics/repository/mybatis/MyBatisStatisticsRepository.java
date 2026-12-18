
package jp.co.sfrontier.ss3.app.statistics.repository.mybatis;

import java.util.List;

import org.springframework.stereotype.Repository;

import jp.co.sfrontier.ss3.app.statistics.dto.StatisticsCount;
import jp.co.sfrontier.ss3.app.statistics.repository.StatisticsRepository;
import lombok.RequiredArgsConstructor;

/**
 * MyBatisを使用して対戦成績の取得を行うクラス。
 */
@Repository
@RequiredArgsConstructor
public class MyBatisStatisticsRepository implements StatisticsRepository {

    /** 対戦成績の集計SQLを実行するMapper */
    private final StatisticsMapper mapper;

    /**
     * {@inheritDoc}
     */
    @Override
    public List<StatisticsCount> findStatisticsByUserId(Long userId) {
        return mapper.findStatisticsByUserId(userId);
    }
}
