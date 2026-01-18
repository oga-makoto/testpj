package com.oga.score.testpj.service;

import java.util.List;

import com.oga.score.testpj.xmlmodel.ScoreXml;

public interface ScoreService {
  /**
   * XML文字列を解析して、バリデーションを行い、
   * チェックをパスしたものだけ抽出する
   * 
   * @return 抽出結果リスト
   */
  public List<ScoreXml> processScoresXml(String xml);

  /**
   * スコアリストをtsvファイルに変換しS3へプットする
   * 
   * @param scoeres スコアリスト
   */
  void putChangedTsvToS3(List<ScoreXml> scoeres);

  int upsertScores(List<ScoreXml> scores);
}
