package com.oga.score.testpj.xmlmodel;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "ScoreXml")
@XmlAccessorType(XmlAccessType.FIELD)
public class ScoreXml {
  /**
   * id
   */
  @NotNull
  @Size(max = 10)
  private String id;

  /**
   * 名前
   */
  @NotNull
  @Size(max = 50)
  private String name;

  /**
   * 点数
   */
  @NotNull
  @Min(0)
  @Max(100)
  private Integer score;

  /**
   * Idの取得
   * 
   * @return Id
   */
  public String getId() {
    return id;
  }

  /**
   * Idの設定
   * 
   * @param id Id
   */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * 名前の取得
   * 
   * @return 名前
   */
  public String getName() {
    return name;
  }

  /**
   * 名前の設定
   * 
   * @param name 名前
   */
  public void setName(String name) {
    this.name = name;
  }

  /**
   * 点数の取得
   * 
   * @return 点数
   */
  public Integer getScore() {
    return score;
  }

  /**
   * 点数の設定
   * 
   * @param score 点数
   */
  public void setScore(Integer score) {
    this.score = score;
  }
}
