package com.oga.score.testpj.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.oga.score.testpj.entity.Score;

@Mapper
public interface ScoreMapper {
  int upsert(Score score);
}
