package com.oga.sc.testpj.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.oga.sc.testpj.entity.Score;

@Mapper
public interface ScoreMapper {
  int upsert(Score score);
}
