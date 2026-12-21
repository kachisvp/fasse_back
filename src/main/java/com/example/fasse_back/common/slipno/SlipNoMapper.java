package com.example.fasse_back.common.slipno;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 伝票番号の採番カウンタ({@code t_slip_no_counter})。SQL は SlipNoMapper.xml に記述する */
@Mapper
public interface SlipNoMapper {

    /**
     * カウンタを 1 増やし(無ければ 1 で作成する)、増やした後の値を返す。
     * 行ロックはトランザクション終了まで保持される。
     */
    long next(@Param("counterName") String counterName);
}
